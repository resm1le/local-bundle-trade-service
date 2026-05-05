package cn.localbundle.trade.domain.trade.service.refund.business.impl;

import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderRefundAggregate;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;
import cn.localbundle.trade.domain.trade.service.refund.business.AbstractRefundOrderStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("unpaid2RefundStrategy")
public class Unpaid2RefundStrategy extends AbstractRefundOrderStrategy {

    @Override
    public void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) {
        log.info("refund unpaid order userId:{} teamId:{} orderId:{}",
                tradeRefundOrderEntity.getUserId(),
                tradeRefundOrderEntity.getTeamId(),
                tradeRefundOrderEntity.getOrderId());

        NotifyTaskEntity notifyTaskEntity = repository.unpaid2Refund(
                TeamOrderRefundAggregate.buildUnpaid2RefundAggregate(tradeRefundOrderEntity, -1));

        sendRefundNotifyMessage(notifyTaskEntity, "UNPAID_TO_REFUND");
        try {
            skuStockService.releaseSkuStock(tradeRefundOrderEntity.getSkuReservationId(), "refund_unpaid_" + tradeRefundOrderEntity.getOutTradeNo());
        } catch (Exception e) {
            log.error("release sku stock on unpaid refund failed reservationId:{}", tradeRefundOrderEntity.getSkuReservationId(), e);
        }
    }

    @Override
    public void reverseStock(TeamRefundSuccess teamRefundSuccess) throws Exception {
        doReverseStock(teamRefundSuccess, "UNPAID_TO_REFUND");
    }
}
