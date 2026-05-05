package cn.localbundle.trade.domain.trade.service;

import cn.localbundle.trade.domain.trade.model.entity.TradePaySettlementEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySuccessEntity;

public interface ITradeSettlementOrderService {

    /**
     * 结算团队订单。
     *
     * @param tradePaySuccessEntity 支付成功实体
     * @return 结算结果
     */
    TradePaySettlementEntity settleTeamOrder(TradePaySuccessEntity tradePaySuccessEntity) throws Exception;
}
