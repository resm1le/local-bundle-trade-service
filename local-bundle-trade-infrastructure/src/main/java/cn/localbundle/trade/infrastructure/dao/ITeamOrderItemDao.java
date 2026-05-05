package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.TeamOrderItemPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ITeamOrderItemDao {

    void insert(TeamOrderItemPO teamOrderItemReq);

    TeamOrderItemPO queryTradeOrderByOutTradeNo(TeamOrderItemPO teamOrderItemReq);

    TeamOrderItemPO queryTradeOrderByReservationId(String reservationId);

    Integer queryOrderCountByActivityId(TeamOrderItemPO teamOrderItemReq);

    int updateOrderStatusToComplete(TeamOrderItemPO teamOrderItemReq);

    List<String> queryCompletedOutTradeNoListByTeamId(String teamId);

    List<TeamOrderItemPO> queryInProgressTeamOrderItemsByUserId(TeamOrderItemPO teamOrderItemReq);

    List<TeamOrderItemPO> queryInProgressTeamOrderItemsByRandom(TeamOrderItemPO teamOrderItemReq);

    List<TeamOrderItemPO> queryInProgressTeamOrderItemsByActivityId(Long activityId);

    int unpaid2Refund(TeamOrderItemPO teamOrderItemReq);

    int paid2Refund(TeamOrderItemPO teamOrderItemReq);

    int paidTeam2Refund(TeamOrderItemPO teamOrderItemReq);

    /**
     * 查询已超时但仍未支付的订单明细，供定时退款补偿链路处理。
     *
     * @return 最多返回 10 条候选记录
     */
    List<TeamOrderItemPO> queryTimeoutUnpaidOrderList();

}
