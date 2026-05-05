package cn.localbundle.trade.domain.trade.adapter.repository;

import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderAggregate;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderRefundAggregate;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderSettlementAggregate;
import cn.localbundle.trade.domain.trade.model.entity.PackagePlanEntity;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockEntity;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockReservationEntity;
import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamProgressVO;

import java.util.List;

/**
 * @create 2025-01-11 09:07
 */
public interface ITradeRepository {

    TradeOrderEntity queryTradeOrderByOutTradeNo(String userId, String outTradeNo);

    TradeOrderEntity lockTeamOrder(TeamOrderAggregate teamOrderAggregate);

    TeamProgressVO queryTeamProgress(String teamId);

    PackagePlanEntity queryPackagePlanById(Long activityId);

    Integer queryOrderCountByActivityId(Long activityId, String userId);

    TeamOrderEntity queryTeamOrderByTeamId(String teamId);

    NotifyTaskEntity settleTeamOrder(TeamOrderSettlementAggregate teamOrderSettlementAggregate);

    boolean isSCBlackIntercept(String source, String channel);

    List<NotifyTaskEntity> queryUnExecutedNotifyTaskList();

    List<NotifyTaskEntity> queryUnExecutedNotifyTaskList(String teamId);

    List<NotifyTaskEntity> queryNotifyTaskList(String teamId, Integer notifyStatus, String notifyCategory);

    NotifyTaskEntity queryNotifyTaskByUuid(String uuid);

    List<NotifyTaskEntity> queryRetryNotifyTaskList(String teamId);

    Integer queryPendingNotifyTaskCount();

    int updateNotifyTaskStatusSuccess(NotifyTaskEntity notifyTaskEntity);

    int updateNotifyTaskStatusError(NotifyTaskEntity notifyTaskEntity);

    int updateNotifyTaskStatusRetry(NotifyTaskEntity notifyTaskEntity);

    boolean occupyTeamStock(String teamStockKey, String recoveryTeamStockKey, Integer target, Integer validTime);

    void recoveryTeamStock(String recoveryTeamStockKey, Integer validTime);

    NotifyTaskEntity unpaid2Refund(TeamOrderRefundAggregate teamOrderRefundAggregate);

    NotifyTaskEntity paid2Refund(TeamOrderRefundAggregate teamOrderRefundAggregate);

    NotifyTaskEntity paidTeam2Refund(TeamOrderRefundAggregate teamOrderRefundAggregate);

    void refund2AddRecovery(String recoveryTeamStockKey, String orderId);

    List<UserTeamOrderDetailEntity> queryTimeoutUnpaidOrderList();

    SkuStockEntity querySkuStock(String source, String channel, String goodsId);

    List<SkuStockEntity> queryAvailableSkuStockList();

    SkuStockReservationEntity querySkuStockReservation(String reservationId);

    List<SkuStockReservationEntity> querySkuStockReservations(List<String> statuses);

    Integer queryRepairingSkuStockReservationCount();

    void reserveSkuStockRecord(SkuStockReservationEntity skuStockReservationEntity);

    void bindSkuReservationOrder(String reservationId, String orderId, String teamId);

    void confirmSkuStock(String reservationId, String bizNo);

    void releaseReservedSkuStock(String reservationId, String bizNo);

    void refundRestockSkuStock(String reservationId, String bizNo);

    void reconcileSkuStock(String source, String channel, String goodsId, Integer availableStock, Integer reservedStock, Integer soldStock, String bizNo);

    void updateSkuStockReservationStatus(String reservationId, String status);

    TradeOrderEntity queryTradeOrderByReservationId(String reservationId);

}




