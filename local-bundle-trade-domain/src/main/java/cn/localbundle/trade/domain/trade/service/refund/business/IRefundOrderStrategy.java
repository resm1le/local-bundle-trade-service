package cn.localbundle.trade.domain.trade.service.refund.business;

import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;

/**
 * 退款策略接口。
 * 典型策略包括未支付退款、未成团退款和已成团退款。
 */
public interface IRefundOrderStrategy {

    void refundOrder(TradeRefundOrderEntity tradeRefundOrderEntity) throws Exception;

    void reverseStock(TeamRefundSuccess teamRefundSuccess) throws Exception;
}
