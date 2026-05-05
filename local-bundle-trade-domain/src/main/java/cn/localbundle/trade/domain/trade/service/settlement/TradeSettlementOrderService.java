package cn.localbundle.trade.domain.trade.service.settlement;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderSettlementAggregate;
import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySettlementEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySuccessEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import cn.localbundle.trade.domain.trade.service.ITradeSettlementOrderService;
import cn.localbundle.trade.domain.trade.service.ITradeTaskService;
import cn.localbundle.trade.domain.trade.service.settlement.factory.TradeSettlementRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChain;
import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class TradeSettlementOrderService implements ITradeSettlementOrderService {

    @Resource
    private ITradeRepository repository;
    @Resource
    private ThreadPoolExecutor threadPoolExecutor;
    @Resource
    private ITradeTaskService tradeTaskService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private ISkuStockService skuStockService;

    @Resource
    private TradeRuleChain<TradeSettlementRuleCommandEntity, TradeSettlementRuleFilterFactory.DynamicContext, TradeSettlementRuleFilterBackEntity> tradeSettlementRuleFilter;

    @Override
    public TradePaySettlementEntity settleTeamOrder(TradePaySuccessEntity tradePaySuccessEntity) throws Exception {
        log.info("trade settlement service userId:{} outTradeNo:{}", tradePaySuccessEntity.getUserId(), tradePaySuccessEntity.getOutTradeNo());

        TradeSettlementRuleFilterBackEntity tradeSettlementRuleFilterBackEntity = tradeSettlementRuleFilter.apply(
                TradeSettlementRuleCommandEntity.builder()
                        .source(tradePaySuccessEntity.getSource())
                        .channel(tradePaySuccessEntity.getChannel())
                        .userId(tradePaySuccessEntity.getUserId())
                        .outTradeNo(tradePaySuccessEntity.getOutTradeNo())
                        .outTradeTime(tradePaySuccessEntity.getOutTradeTime())
                        .build(),
                new TradeSettlementRuleFilterFactory.DynamicContext());

        String teamId = tradeSettlementRuleFilterBackEntity.getTeamId();
        RLock lock = redissonClient.getLock("local_bundle_trade_settlement_" + teamId);
        boolean locked = lock.tryLock(1, 5, TimeUnit.SECONDS);
        if (!locked) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), "team settlement is in progress, please retry later");
        }

        try {
            TeamOrderEntity teamOrderEntity = TeamOrderEntity.builder()
                    .teamId(teamId)
                    .activityId(tradeSettlementRuleFilterBackEntity.getActivityId())
                    .targetCount(tradeSettlementRuleFilterBackEntity.getTargetCount())
                    .completeCount(tradeSettlementRuleFilterBackEntity.getCompleteCount())
                    .lockCount(tradeSettlementRuleFilterBackEntity.getLockCount())
                    .status(tradeSettlementRuleFilterBackEntity.getStatus())
                    .validStartTime(tradeSettlementRuleFilterBackEntity.getValidStartTime())
                    .validEndTime(tradeSettlementRuleFilterBackEntity.getValidEndTime())
                    .notifyConfigVO(tradeSettlementRuleFilterBackEntity.getNotifyConfigVO())
                    .build();

            TeamOrderSettlementAggregate teamOrderSettlementAggregate = TeamOrderSettlementAggregate.builder()
                    .userEntity(UserEntity.builder().userId(tradePaySuccessEntity.getUserId()).build())
                    .teamOrderEntity(teamOrderEntity)
                    .tradePaySuccessEntity(tradePaySuccessEntity)
                    .build();

            NotifyTaskEntity notifyTaskEntity = repository.settleTeamOrder(teamOrderSettlementAggregate);
            confirmSkuStockWithRetry(tradeSettlementRuleFilterBackEntity.getSkuReservationId(), tradePaySuccessEntity.getOutTradeNo());

            if (null != notifyTaskEntity) {
                threadPoolExecutor.execute(() -> {
                    Map<String, Integer> notifyResultMap = null;
                    try {
                        notifyResultMap = tradeTaskService.execNotifyJob(notifyTaskEntity);
                        log.info("team notify async result:{}", JSON.toJSONString(notifyResultMap));
                    } catch (Exception e) {
                        log.error("team notify async error result:{}", JSON.toJSONString(notifyResultMap), e);
                        throw new AppException(ResponseCode.UN_ERROR.getCode(), e.getMessage());
                    }
                });
            }

            return TradePaySettlementEntity.builder()
                    .source(tradePaySuccessEntity.getSource())
                    .channel(tradePaySuccessEntity.getChannel())
                    .userId(tradePaySuccessEntity.getUserId())
                    .teamId(teamId)
                    .activityId(teamOrderEntity.getActivityId())
                    .outTradeNo(tradePaySuccessEntity.getOutTradeNo())
                    .build();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void confirmSkuStockWithRetry(String reservationId, String outTradeNo) {
        for (int i = 0; i < 2; i++) {
            try {
                skuStockService.confirmSkuStock(reservationId, "settle_" + outTradeNo);
                return;
            } catch (Exception e) {
                log.error("confirm sku stock failed attempt:{} reservationId:{}", i + 1, reservationId, e);
            }
        }
    }

}



