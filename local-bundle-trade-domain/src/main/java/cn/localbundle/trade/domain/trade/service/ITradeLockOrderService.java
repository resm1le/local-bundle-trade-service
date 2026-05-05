package cn.localbundle.trade.domain.trade.service;

import cn.localbundle.trade.domain.trade.model.entity.PayActivityEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayDiscountEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamProgressVO;

public interface ITradeLockOrderService {

    /**
     * 根据外部交易单号查询待支付订单。
     *
     * @param userId 用户 ID
     * @param outTradeNo 外部交易单号
     * @return 待支付交易订单
     */
    TradeOrderEntity queryPendingTradeOrderByOutTradeNo(String userId, String outTradeNo);

    /**
     * 查询团队当前进度。
     *
     * @param teamId 团队 ID
     * @return 团队进度
     */
    TeamProgressVO queryTeamProgress(String teamId);

    /**
     * 锁定团队订单。
     *
     * @param userEntity 用户实体
     * @param payActivityEntity 支付活动实体
     * @param payDiscountEntity 支付优惠实体
     * @return 交易订单
     */
    TradeOrderEntity lockTeamOrder(UserEntity userEntity, PayActivityEntity payActivityEntity, PayDiscountEntity payDiscountEntity) throws Exception;
}
