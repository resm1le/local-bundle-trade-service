package cn.localbundle.trade.domain.trade.service.lock;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderAggregate;
import cn.localbundle.trade.domain.trade.model.entity.PayActivityEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayDiscountEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamProgressVO;
import cn.localbundle.trade.domain.trade.service.ITradeLockOrderService;
import cn.localbundle.trade.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChain;
import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class TradeLockOrderService implements ITradeLockOrderService {

    @Resource
    private ITradeRepository repository;

    @Resource
    private TradeRuleChain<TradeLockRuleCommandEntity, TradeLockRuleFilterFactory.DynamicContext, TradeLockRuleFilterBackEntity> tradeRuleFilter;
    @Resource
    private ISkuStockService skuStockService;

    @Override
    public TradeOrderEntity queryPendingTradeOrderByOutTradeNo(String userId, String outTradeNo) {
        log.info("交易锁单-查询待支付订单 userId:{} outTradeNo:{}", userId, outTradeNo);
        return repository.queryTradeOrderByOutTradeNo(userId, outTradeNo);
    }

    @Override
    public TeamProgressVO queryTeamProgress(String teamId) {
        log.info("交易锁单-查询团队进度 teamId:{}", teamId);
        return repository.queryTeamProgress(teamId);
    }

    @Override
    public TradeOrderEntity lockTeamOrder(UserEntity userEntity, PayActivityEntity payActivityEntity, PayDiscountEntity payDiscountEntity) throws Exception {
        log.info("交易锁单 userId:{} activityId:{} goodsId:{}",
                userEntity.getUserId(), payActivityEntity.getActivityId(), payDiscountEntity.getGoodsId());

        TradeLockRuleFilterBackEntity filterBackEntity = tradeRuleFilter.apply(
                TradeLockRuleCommandEntity.builder()
                        .activityId(payActivityEntity.getActivityId())
                        .userId(userEntity.getUserId())
                        .teamId(payActivityEntity.getTeamId())
                        .source(payDiscountEntity.getSource())
                        .channel(payDiscountEntity.getChannel())
                        .goodsId(payDiscountEntity.getGoodsId())
                        .outTradeNo(payDiscountEntity.getOutTradeNo())
                        .build(),
                new TradeLockRuleFilterFactory.DynamicContext());

        Integer userTakeOrderCount = filterBackEntity.getUserTakeOrderCount();
        TeamOrderAggregate teamOrderAggregate = TeamOrderAggregate.builder()
                .userEntity(userEntity)
                .payActivityEntity(payActivityEntity)
                .payDiscountEntity(payDiscountEntity)
                .userTakeOrderCount(userTakeOrderCount)
                .skuReservationId(filterBackEntity.getSkuReservationId())
                .build();

        try {
            TradeOrderEntity tradeOrderEntity = repository.lockTeamOrder(teamOrderAggregate);
            skuStockService.submitReleaseDelay(cn.localbundle.trade.domain.trade.model.entity.SkuStockDelayMessage.builder()
                    .reservationId(filterBackEntity.getSkuReservationId())
                    .outTradeNo(payDiscountEntity.getOutTradeNo())
                    .source(payDiscountEntity.getSource())
                    .channel(payDiscountEntity.getChannel())
                    .goodsId(payDiscountEntity.getGoodsId())
                    .build(), payActivityEntity.getValidTime().longValue());
            return tradeOrderEntity;
        } catch (Exception e) {
            repository.recoveryTeamStock(filterBackEntity.getRecoveryTeamStockKey(), payActivityEntity.getValidTime());
            if (null != filterBackEntity && null != filterBackEntity.getSkuReservationId()) {
                try {
                    skuStockService.releaseSkuStock(filterBackEntity.getSkuReservationId(), "lock_fail_" + payDiscountEntity.getOutTradeNo());
                } catch (Exception ex) {
                    log.error("release sku stock after lock failure error reservationId:{}", filterBackEntity.getSkuReservationId(), ex);
                }
            }
            throw e;
        }
    }
}
