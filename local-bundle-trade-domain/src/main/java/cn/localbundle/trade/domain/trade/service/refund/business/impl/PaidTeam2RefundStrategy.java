package cn.localbundle.trade.domain.trade.service.refund.business.impl;

import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderRefundAggregate;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;
import cn.localbundle.trade.domain.trade.service.refund.business.AbstractRefundOrderStrategy;
import cn.localbundle.trade.types.enums.TeamOrderStatusEnumVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("paidTeam2RefundStrategy")
public class PaidTeam2RefundStrategy extends AbstractRefundOrderStrategy {

    @Override
    public void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) {
        log.info("refund paid complete order userId:{} teamId:{} orderId:{}",
                tradeRefundOrderEntity.getUserId(),
                tradeRefundOrderEntity.getTeamId(),
                tradeRefundOrderEntity.getOrderId());

        TeamOrderEntity teamOrderEntity = repository.queryTeamOrderByTeamId(tradeRefundOrderEntity.getTeamId());
        Integer completeCount = teamOrderEntity.getCompleteCount();
        TeamOrderStatusEnumVO teamOrderStatusEnumVO =
                completeCount == 1 ? TeamOrderStatusEnumVO.FAIL : TeamOrderStatusEnumVO.COMPLETE_FAIL;

        NotifyTaskEntity notifyTaskEntity = repository.paidTeam2Refund(
                TeamOrderRefundAggregate.buildPaidTeam2RefundAggregate(
                        tradeRefundOrderEntity, -1, -1, teamOrderStatusEnumVO));

        sendRefundNotifyMessage(notifyTaskEntity, "PAID_TEAM_TO_REFUND");
        try {
            skuStockService.refundRestockSkuStock(tradeRefundOrderEntity.getSkuReservationId(), "refund_paid_team_" + tradeRefundOrderEntity.getOutTradeNo());
        } catch (Exception e) {
            log.error("refund restock sku stock failed reservationId:{}", tradeRefundOrderEntity.getSkuReservationId(), e);
        }
    }

    @Override
    public void reverseStock(TeamRefundSuccess teamRefundSuccess) throws Exception {
        log.info("refund success after paid complete, no need to recover team stock {} {} {}",
                teamRefundSuccess.getUserId(), teamRefundSuccess.getActivityId(), teamRefundSuccess.getTeamId());
    }
}
