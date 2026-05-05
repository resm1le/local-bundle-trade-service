package cn.localbundle.trade.domain.trade.service;

import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;

import java.util.List;

/**
 * 退款逆向流程接口。
 */
public interface ITradeRefundOrderService {

    TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity tradeRefundCommandEntity) throws Exception;

    /**
     * 退款成功后恢复团队锁定库存。
     *
     * @param teamRefundSuccess 退款成功消息
     */
    void restoreTeamLockStock(TeamRefundSuccess teamRefundSuccess) throws Exception;

    /**
     * 查询超时未支付订单列表。
     * 条件为当前时间不在活动有效期内，状态为初始锁定，且外部支付时间为空。
     *
     * @return 超时未支付订单列表，最多 10 条
     */
    List<UserTeamOrderDetailEntity> queryTimeoutUnpaidOrderList();
}
