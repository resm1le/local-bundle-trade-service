package cn.localbundle.trade.domain.trade.service.refund.business;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;
import cn.localbundle.trade.domain.trade.service.ITradeTaskService;
import cn.localbundle.trade.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
public abstract class AbstractRefundOrderStrategy implements IRefundOrderStrategy {

    @Resource
    protected ITradeRepository repository;
    @Resource
    protected ITradeTaskService tradeTaskService;
    @Resource
    protected ThreadPoolExecutor threadPoolExecutor;
    @Resource
    protected ISkuStockService skuStockService;

    protected void sendRefundNotifyMessage(NotifyTaskEntity notifyTaskEntity, String refundType) {
        if (notifyTaskEntity != null) {
            threadPoolExecutor.execute(() -> {
                Map<String, Integer> notifyResultMap = null;
                try {
                    notifyResultMap = tradeTaskService.execNotifyJob(notifyTaskEntity);
                    log.info("refund notify success({}) result:{}", refundType, JSON.toJSONString(notifyResultMap));
                } catch (Exception e) {
                    log.error("refund notify failed({}) result:{}", refundType, JSON.toJSONString(notifyResultMap), e);
                    throw new AppException(e.getMessage());
                }
            });
        }
    }

    protected void doReverseStock(TeamRefundSuccess teamRefundSuccess, String refundType) throws Exception {
        log.info("refund reverse team stock {} {} {} {}", refundType, teamRefundSuccess.getUserId(), teamRefundSuccess.getActivityId(), teamRefundSuccess.getTeamId());
        String recoveryTeamStockKey = TradeLockRuleFilterFactory.generateRecoveryTeamStockKey(
                teamRefundSuccess.getActivityId(), teamRefundSuccess.getTeamId());
        repository.refund2AddRecovery(recoveryTeamStockKey, teamRefundSuccess.getOrderId());
    }
}
