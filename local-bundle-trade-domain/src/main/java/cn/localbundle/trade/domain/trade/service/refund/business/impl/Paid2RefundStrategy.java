package cn.localbundle.trade.domain.trade.service.refund.business.impl;

import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderRefundAggregate;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;
import cn.localbundle.trade.domain.trade.service.refund.business.AbstractRefundOrderStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("paid2RefundStrategy")
public class Paid2RefundStrategy extends AbstractRefundOrderStrategy {

    @Override
    public void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) throws Exception {
        log.info("refund paid order userId:{} teamId:{} orderId:{}",
                tradeRefundOrderEntity.getUserId(),
                tradeRefundOrderEntity.getTeamId(),
                tradeRefundOrderEntity.getOrderId());

        NotifyTaskEntity notifyTaskEntity = repository.paid2Refund(
                TeamOrderRefundAggregate.buildPaid2RefundAggregate(tradeRefundOrderEntity, -1, -1));

        sendRefundNotifyMessage(notifyTaskEntity, "PAID_TO_REFUND");
        try {
            skuStockService.refundRestockSkuStock(tradeRefundOrderEntity.getSkuReservationId(), "refund_paid_" + tradeRefundOrderEntity.getOutTradeNo());
        } catch (Exception e) {
            log.error("refund restock sku stock failed reservationId:{}", tradeRefundOrderEntity.getSkuReservationId(), e);
        }
    }

    @Override
    public void reverseStock(TeamRefundSuccess teamRefundSuccess) throws Exception {
        doReverseStock(teamRefundSuccess, "PAID_TO_REFUND");
    }
}
