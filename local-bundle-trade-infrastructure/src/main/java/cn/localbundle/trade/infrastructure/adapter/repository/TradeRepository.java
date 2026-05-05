package cn.localbundle.trade.infrastructure.adapter.repository;

import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderAggregate;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderRefundAggregate;
import cn.localbundle.trade.domain.trade.model.aggregate.TeamOrderSettlementAggregate;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.entity.PackagePlanEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayActivityEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayDiscountEntity;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockEntity;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockReservationEntity;
import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySuccessEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import cn.localbundle.trade.domain.trade.model.valobj.NotifyConfigVO;
import cn.localbundle.trade.domain.trade.model.valobj.NotifyTypeEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.RefundTypeEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.SkuStockFlowChangeTypeEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.SkuStockReservationStatusEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.TaskNotifyCategoryEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.TeamProgressVO;
import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import cn.localbundle.trade.infrastructure.dao.IPackagePlanDao;
import cn.localbundle.trade.infrastructure.dao.INotifyTaskDao;
import cn.localbundle.trade.infrastructure.dao.ISkuStockDao;
import cn.localbundle.trade.infrastructure.dao.ISkuStockFlowDao;
import cn.localbundle.trade.infrastructure.dao.ISkuStockReservationDao;
import cn.localbundle.trade.infrastructure.dao.ITeamOrderDao;
import cn.localbundle.trade.infrastructure.dao.ITeamOrderItemDao;
import cn.localbundle.trade.infrastructure.dao.po.NotifyTask;
import cn.localbundle.trade.infrastructure.dao.po.PackagePlanPO;
import cn.localbundle.trade.infrastructure.dao.po.SkuStockFlowPO;
import cn.localbundle.trade.infrastructure.dao.po.SkuStockPO;
import cn.localbundle.trade.infrastructure.dao.po.SkuStockReservationPO;
import cn.localbundle.trade.infrastructure.dao.po.TeamOrderItemPO;
import cn.localbundle.trade.infrastructure.dao.po.TeamOrderPO;
import cn.localbundle.trade.infrastructure.dcc.DCCService;
import cn.localbundle.trade.infrastructure.redis.IRedisService;
import cn.localbundle.trade.types.common.Constants;
import cn.localbundle.trade.types.enums.ActivityStatusEnumVO;
import cn.localbundle.trade.types.enums.NotifyTaskHTTPEnumVO;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.enums.TeamOrderStatusEnumVO;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class TradeRepository implements ITradeRepository {

    @Resource
    private IPackagePlanDao packagePlanDao;
    @Resource
    private ITeamOrderDao teamOrderDao;
    @Resource
    private ITeamOrderItemDao teamOrderItemDao;
    @Resource
    private INotifyTaskDao notifyTaskDao;
    @Resource
    private ISkuStockDao skuStockDao;
    @Resource
    private ISkuStockReservationDao skuStockReservationDao;
    @Resource
    private ISkuStockFlowDao skuStockFlowDao;
    @Resource
    private DCCService dccService;
    @Resource
    private IRedisService redisService;

    @Value("${spring.rabbitmq.config.producer.topic_team_success.routing_key}")
    private String topicTeamSuccess;

    @Value("${spring.rabbitmq.config.producer.topic_team_refund.routing_key}")
    private String topicTeamRefund;

    @Override
    public TradeOrderEntity queryTradeOrderByOutTradeNo(String userId, String outTradeNo) {
        TeamOrderItemPO request = new TeamOrderItemPO();
        request.setUserId(userId);
        request.setOutTradeNo(outTradeNo);
        TeamOrderItemPO record = teamOrderItemDao.queryTradeOrderByOutTradeNo(request);
        if (null == record) {
            return null;
        }

        return TradeOrderEntity.builder()
                .teamId(record.getTeamId())
                .orderId(record.getOrderId())
                .activityId(record.getActivityId())
                .goodsId(record.getGoodsId())
                .source(record.getSource())
                .channel(record.getChannel())
                .originalPrice(record.getOriginalPrice())
                .deductionPrice(record.getDeductionPrice())
                .payPrice(record.getPayPrice())
                .outTradeNo(record.getOutTradeNo())
                .outTradeTime(record.getOutTradeTime())
                .skuReservationId(record.getSkuReservationId())
                .tradeOrderStatusEnumVO(TradeOrderStatusEnumVO.valueOf(record.getStatus()))
                .build();
    }

    @Override
    public TradeOrderEntity queryTradeOrderByReservationId(String reservationId) {
        TeamOrderItemPO record = teamOrderItemDao.queryTradeOrderByReservationId(reservationId);
        if (null == record) {
            return null;
        }

        return TradeOrderEntity.builder()
                .teamId(record.getTeamId())
                .orderId(record.getOrderId())
                .activityId(record.getActivityId())
                .goodsId(record.getGoodsId())
                .source(record.getSource())
                .channel(record.getChannel())
                .originalPrice(record.getOriginalPrice())
                .deductionPrice(record.getDeductionPrice())
                .payPrice(record.getPayPrice())
                .outTradeNo(record.getOutTradeNo())
                .outTradeTime(record.getOutTradeTime())
                .skuReservationId(record.getSkuReservationId())
                .tradeOrderStatusEnumVO(TradeOrderStatusEnumVO.valueOf(record.getStatus()))
                .build();
    }

    @Override
    @Transactional(timeout = 500)
    public TradeOrderEntity lockTeamOrder(TeamOrderAggregate teamOrderAggregate) {
        UserEntity userEntity = teamOrderAggregate.getUserEntity();
        PayActivityEntity payActivityEntity = teamOrderAggregate.getPayActivityEntity();
        PayDiscountEntity payDiscountEntity = teamOrderAggregate.getPayDiscountEntity();
        NotifyConfigVO notifyConfigVO = payDiscountEntity.getNotifyConfigVO();
        Integer userTakeOrderCount = teamOrderAggregate.getUserTakeOrderCount();
        String skuReservationId = teamOrderAggregate.getSkuReservationId();

        String teamId = payActivityEntity.getTeamId();
        if (StringUtils.isBlank(teamId)) {
            teamId = RandomStringUtils.randomNumeric(8);
            TeamOrderPO teamOrder = TeamOrderPO.builder()
                    .teamId(teamId)
                    .activityId(payActivityEntity.getActivityId())
                    .source(payDiscountEntity.getSource())
                    .channel(payDiscountEntity.getChannel())
                    .originalPrice(payDiscountEntity.getOriginalPrice())
                    .deductionPrice(payDiscountEntity.getDeductionPrice())
                    .payPrice(payDiscountEntity.getPayPrice())
                    .targetCount(payActivityEntity.getTargetCount())
                    .completeCount(0)
                    .lockCount(1)
                    .validStartTime(payActivityEntity.getStartTime())
                    .validEndTime(payActivityEntity.getEndTime())
                    .notifyType(notifyConfigVO.getNotifyType().getCode())
                    .notifyUrl(notifyConfigVO.getNotifyUrl())
                    .build();
            teamOrderDao.insert(teamOrder);
        } else {
            int updated = teamOrderDao.updateAddLockCount(teamId);
            if (1 != updated) {
                throw new AppException(ResponseCode.E0005);
            }
        }

        Date currentDate = new Date();
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTime(currentDate);
        calendar.add(java.util.Calendar.MINUTE, payActivityEntity.getValidTime());

        String orderId = RandomStringUtils.randomNumeric(12);
        reserveSkuStockRecord(SkuStockReservationEntity.builder()
                .reservationId(skuReservationId)
                .outTradeNo(payDiscountEntity.getOutTradeNo())
                .orderId(orderId)
                .teamId(teamId)
                .userId(userEntity.getUserId())
                .source(payDiscountEntity.getSource())
                .channel(payDiscountEntity.getChannel())
                .goodsId(payDiscountEntity.getGoodsId())
                .quantity(1)
                .status(SkuStockReservationStatusEnumVO.RESERVED)
                .expireTime(calendar.getTime())
                .lockRequestId(payDiscountEntity.getOutTradeNo())
                .build());
        TeamOrderItemPO request = TeamOrderItemPO.builder()
                .userId(userEntity.getUserId())
                .teamId(teamId)
                .orderId(orderId)
                .activityId(payActivityEntity.getActivityId())
                .startTime(currentDate)
                .endTime(calendar.getTime())
                .goodsId(payDiscountEntity.getGoodsId())
                .source(payDiscountEntity.getSource())
                .channel(payDiscountEntity.getChannel())
                .originalPrice(payDiscountEntity.getOriginalPrice())
                .deductionPrice(payDiscountEntity.getDeductionPrice())
                .payPrice(payDiscountEntity.getPayPrice())
                .status(TradeOrderStatusEnumVO.CREATE.getCode())
                .outTradeNo(payDiscountEntity.getOutTradeNo())
                .skuReservationId(skuReservationId)
                .bizId(payActivityEntity.getActivityId() + Constants.UNDERLINE + userEntity.getUserId() + Constants.UNDERLINE + (userTakeOrderCount + 1))
                .build();
        try {
            teamOrderItemDao.insert(request);
        } catch (DuplicateKeyException e) {
            throw new AppException(ResponseCode.INDEX_EXCEPTION);
        }

        return TradeOrderEntity.builder()
                .orderId(orderId)
                .originalPrice(payDiscountEntity.getOriginalPrice())
                .deductionPrice(payDiscountEntity.getDeductionPrice())
                .payPrice(payDiscountEntity.getPayPrice())
                .tradeOrderStatusEnumVO(TradeOrderStatusEnumVO.CREATE)
                .teamId(teamId)
                .skuReservationId(skuReservationId)
                .build();
    }

    @Override
    public TeamProgressVO queryTeamProgress(String teamId) {
        TeamOrderPO teamOrder = teamOrderDao.queryTeamProgress(teamId);
        if (null == teamOrder) {
            return null;
        }
        return TeamProgressVO.builder()
                .completeCount(teamOrder.getCompleteCount())
                .targetCount(teamOrder.getTargetCount())
                .lockCount(teamOrder.getLockCount())
                .build();
    }

    @Override
    public PackagePlanEntity queryPackagePlanById(Long activityId) {
        PackagePlanPO packagePlan = packagePlanDao.queryPackagePlanByActivityId(activityId);
        if (null == packagePlan) {
            return null;
        }
        return PackagePlanEntity.builder()
                .activityId(packagePlan.getActivityId())
                .activityName(packagePlan.getActivityName())
                .discountId(packagePlan.getDiscountId())
                .groupType(packagePlan.getGroupType())
                .takeLimitCount(packagePlan.getTakeLimitCount())
                .target(packagePlan.getTarget())
                .validTime(packagePlan.getValidTime())
                .status(ActivityStatusEnumVO.valueOf(packagePlan.getStatus()))
                .startTime(packagePlan.getStartTime())
                .endTime(packagePlan.getEndTime())
                .tagId(packagePlan.getTagId())
                .tagScope(packagePlan.getTagScope())
                .build();
    }

    @Override
    public Integer queryOrderCountByActivityId(Long activityId, String userId) {
        TeamOrderItemPO request = new TeamOrderItemPO();
        request.setActivityId(activityId);
        request.setUserId(userId);
        return teamOrderItemDao.queryOrderCountByActivityId(request);
    }

    @Override
    public TeamOrderEntity queryTeamOrderByTeamId(String teamId) {
        TeamOrderPO teamOrder = teamOrderDao.queryTeamOrderByTeamId(teamId);
        if (null == teamOrder) {
            return null;
        }
        return TeamOrderEntity.builder()
                .teamId(teamOrder.getTeamId())
                .activityId(teamOrder.getActivityId())
                .targetCount(teamOrder.getTargetCount())
                .completeCount(teamOrder.getCompleteCount())
                .lockCount(teamOrder.getLockCount())
                .status(TeamOrderStatusEnumVO.valueOf(teamOrder.getStatus()))
                .validStartTime(teamOrder.getValidStartTime())
                .validEndTime(teamOrder.getValidEndTime())
                .notifyConfigVO(NotifyConfigVO.builder()
                        .notifyType(NotifyTypeEnumVO.valueOf(teamOrder.getNotifyType()))
                        .notifyUrl(teamOrder.getNotifyUrl())
                        .notifyMQ(topicTeamSuccess)
                        .build())
                .build();
    }

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity settleTeamOrder(TeamOrderSettlementAggregate aggregate) {
        UserEntity userEntity = aggregate.getUserEntity();
        TeamOrderEntity teamOrderEntity = aggregate.getTeamOrderEntity();
        NotifyConfigVO notifyConfigVO = teamOrderEntity.getNotifyConfigVO();
        TradePaySuccessEntity tradePaySuccessEntity = aggregate.getTradePaySuccessEntity();

        TeamOrderItemPO orderListReq = new TeamOrderItemPO();
        orderListReq.setUserId(userEntity.getUserId());
        orderListReq.setOutTradeNo(tradePaySuccessEntity.getOutTradeNo());
        orderListReq.setOutTradeTime(tradePaySuccessEntity.getOutTradeTime());

        int updateOrderListStatusCount = teamOrderItemDao.updateOrderStatusToComplete(orderListReq);
        if (1 != updateOrderListStatusCount) {
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        int updateAddCount = teamOrderDao.updateAddCompleteCount(teamOrderEntity.getTeamId());
        if (1 != updateAddCount) {
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        if (teamOrderEntity.getTargetCount() - teamOrderEntity.getCompleteCount() == 1) {
            int updateOrderStatusCount = teamOrderDao.updateOrderStatusToComplete(teamOrderEntity.getTeamId());
            if (1 != updateOrderStatusCount) {
                throw new AppException(ResponseCode.UPDATE_ZERO);
            }

            List<String> outTradeNoList = teamOrderItemDao.queryCompletedOutTradeNoListByTeamId(teamOrderEntity.getTeamId());
            NotifyTask notifyTask = buildSettlementNotifyTask(teamOrderEntity, notifyConfigVO, tradePaySuccessEntity.getOutTradeNo(), outTradeNoList);
            notifyTaskDao.insert(notifyTask);
            return buildNotifyTaskEntity(notifyTask);
        }

        return null;
    }

    @Override
    public boolean isSCBlackIntercept(String source, String channel) {
        return dccService.isSCBlackIntercept(source, channel);
    }

    @Override
    public List<NotifyTaskEntity> queryUnExecutedNotifyTaskList() {
        List<NotifyTask> notifyTaskList = notifyTaskDao.queryUnExecutedNotifyTaskList();
        if (notifyTaskList.isEmpty()) {
            return new ArrayList<>();
        }
        return notifyTaskList.stream().map(this::buildNotifyTaskEntity).collect(Collectors.toList());
    }

    @Override
    public List<NotifyTaskEntity> queryUnExecutedNotifyTaskList(String teamId) {
        NotifyTask notifyTask = notifyTaskDao.queryUnExecutedNotifyTaskByTeamId(teamId);
        if (null == notifyTask) {
            return new ArrayList<>();
        }
        return Collections.singletonList(buildNotifyTaskEntity(notifyTask));
    }

    @Override
    public List<NotifyTaskEntity> queryNotifyTaskList(String teamId, Integer notifyStatus, String notifyCategory) {
        return notifyTaskDao.queryNotifyTaskList(teamId, notifyStatus, notifyCategory).stream()
                .map(this::buildNotifyTaskEntity)
                .collect(Collectors.toList());
    }

    @Override
    public NotifyTaskEntity queryNotifyTaskByUuid(String uuid) {
        NotifyTask notifyTask = notifyTaskDao.queryNotifyTaskByUuid(uuid);
        if (null == notifyTask) {
            return null;
        }
        return buildNotifyTaskEntity(notifyTask);
    }

    @Override
    public List<NotifyTaskEntity> queryRetryNotifyTaskList(String teamId) {
        return notifyTaskDao.queryRetryNotifyTaskList(teamId).stream()
                .map(this::buildNotifyTaskEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Integer queryPendingNotifyTaskCount() {
        Integer count = notifyTaskDao.queryPendingNotifyTaskCount();
        return null == count ? 0 : count;
    }

    @Override
    public int updateNotifyTaskStatusSuccess(NotifyTaskEntity notifyTaskEntity) {
        NotifyTask notifyTask = NotifyTask.builder()
                .teamId(notifyTaskEntity.getTeamId())
                .uuid(notifyTaskEntity.getUuid())
                .build();
        return notifyTaskDao.updateNotifyTaskStatusSuccess(notifyTask);
    }

    @Override
    public int updateNotifyTaskStatusError(NotifyTaskEntity notifyTaskEntity) {
        NotifyTask notifyTask = NotifyTask.builder()
                .teamId(notifyTaskEntity.getTeamId())
                .uuid(notifyTaskEntity.getUuid())
                .build();
        return notifyTaskDao.updateNotifyTaskStatusError(notifyTask);
    }

    @Override
    public int updateNotifyTaskStatusRetry(NotifyTaskEntity notifyTaskEntity) {
        NotifyTask notifyTask = NotifyTask.builder()
                .teamId(notifyTaskEntity.getTeamId())
                .uuid(notifyTaskEntity.getUuid())
                .build();
        return notifyTaskDao.updateNotifyTaskStatusRetry(notifyTask);
    }

    @Override
    public boolean occupyTeamStock(String teamStockKey, String recoveryTeamStockKey, Integer target, Integer validTime) {
        Long recoveryCount = redisService.getAtomicLong(recoveryTeamStockKey);
        recoveryCount = null == recoveryCount ? 0 : recoveryCount;

        long occupy = redisService.incr(teamStockKey) + 1;
        if (occupy > target + recoveryCount) {
            redisService.decr(teamStockKey);
            return false;
        }

        String lockKey = teamStockKey + Constants.UNDERLINE + occupy;
        Boolean lock = redisService.setNx(lockKey, validTime + 60L, TimeUnit.MINUTES);
        if (!lock) {
            log.info("occupy team stock lock failed. key={}", lockKey);
        }
        return lock;
    }

    @Override
    public void recoveryTeamStock(String recoveryTeamStockKey, Integer validTime) {
        if (StringUtils.isBlank(recoveryTeamStockKey)) {
            return;
        }
        redisService.incr(recoveryTeamStockKey);
    }

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity unpaid2Refund(TeamOrderRefundAggregate aggregate) {
        TradeRefundOrderEntity refundOrderEntity = aggregate.getTradeRefundOrderEntity();
        TeamProgressVO teamProgress = aggregate.getTeamProgress();

        TeamOrderItemPO orderListReq = new TeamOrderItemPO();
        orderListReq.setUserId(refundOrderEntity.getUserId());
        orderListReq.setOrderId(refundOrderEntity.getOrderId());

        int updateOrderListCount = teamOrderItemDao.unpaid2Refund(orderListReq);
        if (1 != updateOrderListCount) {
            log.error("unpaid2Refund update order list failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        TeamOrderPO teamOrderReq = new TeamOrderPO();
        teamOrderReq.setTeamId(refundOrderEntity.getTeamId());
        teamOrderReq.setLockCount(teamProgress.getLockCount());

        int updateTeamOrderCount = teamOrderDao.unpaid2Refund(teamOrderReq);
        if (1 != updateTeamOrderCount) {
            log.error("unpaid2Refund update team order failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        NotifyTask notifyTask = buildRefundNotifyTask(refundOrderEntity, TaskNotifyCategoryEnumVO.TRADE_UNPAID2REFUND, RefundTypeEnumVO.UNPAID_UNLOCK);
        notifyTaskDao.insert(notifyTask);
        return buildNotifyTaskEntity(notifyTask);
    }

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity paid2Refund(TeamOrderRefundAggregate aggregate) {
        TradeRefundOrderEntity refundOrderEntity = aggregate.getTradeRefundOrderEntity();
        TeamProgressVO teamProgress = aggregate.getTeamProgress();

        TeamOrderItemPO orderListReq = new TeamOrderItemPO();
        orderListReq.setUserId(refundOrderEntity.getUserId());
        orderListReq.setOrderId(refundOrderEntity.getOrderId());

        int updateOrderListCount = teamOrderItemDao.paid2Refund(orderListReq);
        if (1 != updateOrderListCount) {
            log.error("paid2Refund update order list failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        TeamOrderPO teamOrderReq = new TeamOrderPO();
        teamOrderReq.setTeamId(refundOrderEntity.getTeamId());
        teamOrderReq.setLockCount(teamProgress.getLockCount());
        teamOrderReq.setCompleteCount(teamProgress.getCompleteCount());

        int updateTeamOrderCount = teamOrderDao.paid2Refund(teamOrderReq);
        if (1 != updateTeamOrderCount) {
            log.error("paid2Refund update team order failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        NotifyTask notifyTask = buildRefundNotifyTask(refundOrderEntity, TaskNotifyCategoryEnumVO.TRADE_PAID2REFUND, RefundTypeEnumVO.PAID_UNFORMED);
        notifyTaskDao.insert(notifyTask);
        return buildNotifyTaskEntity(notifyTask);
    }

    @Override
    @Transactional(timeout = 5000)
    public NotifyTaskEntity paidTeam2Refund(TeamOrderRefundAggregate aggregate) {
        TradeRefundOrderEntity refundOrderEntity = aggregate.getTradeRefundOrderEntity();
        TeamProgressVO teamProgress = aggregate.getTeamProgress();
        TeamOrderStatusEnumVO teamOrderStatus = aggregate.getTeamOrderStatusEnumVO();

        TeamOrderItemPO orderListReq = new TeamOrderItemPO();
        orderListReq.setUserId(refundOrderEntity.getUserId());
        orderListReq.setOrderId(refundOrderEntity.getOrderId());

        int updateOrderListCount = teamOrderItemDao.paidTeam2Refund(orderListReq);
        if (1 != updateOrderListCount) {
            log.error("paidTeam2Refund update order list failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        TeamOrderPO teamOrderReq = new TeamOrderPO();
        teamOrderReq.setTeamId(refundOrderEntity.getTeamId());
        teamOrderReq.setLockCount(teamProgress.getLockCount());
        teamOrderReq.setCompleteCount(teamProgress.getCompleteCount());

        if (TeamOrderStatusEnumVO.COMPLETE_FAIL.equals(teamOrderStatus)) {
            int updated = teamOrderDao.paidTeam2Refund(teamOrderReq);
            if (1 != updated) {
                log.error("paidTeam2Refund update team order failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
                throw new AppException(ResponseCode.UPDATE_ZERO);
            }
        } else if (TeamOrderStatusEnumVO.FAIL.equals(teamOrderStatus)) {
            int updated = teamOrderDao.paidTeam2RefundFail(teamOrderReq);
            if (1 != updated) {
                log.error("paidTeam2RefundFail update team order failed. userId={}, orderId={}", refundOrderEntity.getUserId(), refundOrderEntity.getOrderId());
                throw new AppException(ResponseCode.UPDATE_ZERO);
            }
        }

        NotifyTask notifyTask = buildRefundNotifyTask(refundOrderEntity, TaskNotifyCategoryEnumVO.TRADE_PAID_TEAM2REFUND, RefundTypeEnumVO.PAID_FORMED);
        notifyTaskDao.insert(notifyTask);
        return buildNotifyTaskEntity(notifyTask);
    }

    @Override
    public void refund2AddRecovery(String recoveryTeamStockKey, String orderId) {
        if (StringUtils.isBlank(recoveryTeamStockKey) || StringUtils.isBlank(orderId)) {
            return;
        }

        String lockKey = "refund_lock_" + orderId;
        Boolean lockAcquired = redisService.setNx(lockKey, 30L * 24 * 60, TimeUnit.MINUTES);
        if (!lockAcquired) {
            log.warn("refund recovery already processed. orderId={}", orderId);
            return;
        }

        try {
            redisService.incr(recoveryTeamStockKey);
            log.info("refund recovery added. orderId={}, recoveryKey={}", orderId, recoveryTeamStockKey);
        } catch (Exception e) {
            log.error("refund recovery failed. orderId={}, recoveryKey={}", orderId, recoveryTeamStockKey, e);
            redisService.remove(lockKey);
            throw e;
        }
    }

    @Override
    public List<UserTeamOrderDetailEntity> queryTimeoutUnpaidOrderList() {
        List<TeamOrderItemPO> teamOrderItems = teamOrderItemDao.queryTimeoutUnpaidOrderList();
        if (null == teamOrderItems || teamOrderItems.isEmpty()) {
            return new ArrayList<>();
        }

        Set<String> teamIds = teamOrderItems.stream()
                .map(TeamOrderItemPO::getTeamId)
                .collect(Collectors.toSet());

        List<TeamOrderPO> teamOrders = teamOrderDao.queryTeamOrdersByTeamIds(teamIds);
        if (null == teamOrders || teamOrders.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, TeamOrderPO> teamOrderMap = teamOrders.stream()
                .collect(Collectors.toMap(TeamOrderPO::getTeamId, order -> order));

        List<UserTeamOrderDetailEntity> result = new ArrayList<>();
        for (TeamOrderItemPO orderList : teamOrderItems) {
            TeamOrderPO teamOrder = teamOrderMap.get(orderList.getTeamId());
            if (null == teamOrder) {
                continue;
            }

            result.add(UserTeamOrderDetailEntity.builder()
                    .userId(orderList.getUserId())
                    .teamId(teamOrder.getTeamId())
                    .activityId(teamOrder.getActivityId())
                    .targetCount(teamOrder.getTargetCount())
                    .completeCount(teamOrder.getCompleteCount())
                    .lockCount(teamOrder.getLockCount())
                    .validStartTime(teamOrder.getValidStartTime())
                    .validEndTime(teamOrder.getValidEndTime())
                    .outTradeNo(orderList.getOutTradeNo())
                    .source(orderList.getSource())
                    .channel(orderList.getChannel())
                    .skuReservationId(orderList.getSkuReservationId())
                    .build());
        }
        return result;
    }

    @Override
    public SkuStockEntity querySkuStock(String source, String channel, String goodsId) {
        return buildSkuStockEntity(skuStockDao.querySkuStock(SkuStockPO.builder()
                .source(source)
                .channel(channel)
                .goodsId(goodsId)
                .build()));
    }

    @Override
    public List<SkuStockEntity> queryAvailableSkuStockList() {
        return skuStockDao.queryAvailableSkuStockList().stream()
                .map(this::buildSkuStockEntity)
                .collect(Collectors.toList());
    }

    @Override
    public SkuStockReservationEntity querySkuStockReservation(String reservationId) {
        return buildSkuStockReservationEntity(skuStockReservationDao.queryByReservationId(reservationId));
    }

    @Override
    public List<SkuStockReservationEntity> querySkuStockReservations(List<String> statuses) {
        return skuStockReservationDao.queryByStatuses(statuses).stream()
                .map(this::buildSkuStockReservationEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Integer queryRepairingSkuStockReservationCount() {
        Integer count = skuStockReservationDao.queryRepairingCount();
        return null == count ? 0 : count;
    }

    @Override
    public void reserveSkuStockRecord(SkuStockReservationEntity skuStockReservationEntity) {
        SkuStockReservationPO existing = skuStockReservationDao.queryByReservationId(skuStockReservationEntity.getReservationId());
        if (null != existing) {
            skuStockReservationDao.updateOrderBinding(SkuStockReservationPO.builder()
                    .reservationId(skuStockReservationEntity.getReservationId())
                    .orderId(skuStockReservationEntity.getOrderId())
                    .teamId(skuStockReservationEntity.getTeamId())
                    .build());
            return;
        }

        SkuStockPO beforeStock = requireSkuStock(
                skuStockReservationEntity.getSource(),
                skuStockReservationEntity.getChannel(),
                skuStockReservationEntity.getGoodsId()
        );

        int updated = skuStockDao.reserveStock(SkuStockPO.builder()
                .source(skuStockReservationEntity.getSource())
                .channel(skuStockReservationEntity.getChannel())
                .goodsId(skuStockReservationEntity.getGoodsId())
                .availableStock(skuStockReservationEntity.getQuantity())
                .reservedStock(skuStockReservationEntity.getQuantity())
                .build());
        if (1 != updated) {
            throw new AppException(ResponseCode.E0107);
        }

        skuStockReservationDao.insert(SkuStockReservationPO.builder()
                .reservationId(skuStockReservationEntity.getReservationId())
                .outTradeNo(skuStockReservationEntity.getOutTradeNo())
                .orderId(skuStockReservationEntity.getOrderId())
                .teamId(skuStockReservationEntity.getTeamId())
                .userId(skuStockReservationEntity.getUserId())
                .source(skuStockReservationEntity.getSource())
                .channel(skuStockReservationEntity.getChannel())
                .goodsId(skuStockReservationEntity.getGoodsId())
                .quantity(skuStockReservationEntity.getQuantity())
                .status(skuStockReservationEntity.getStatus().getCode())
                .expireTime(skuStockReservationEntity.getExpireTime())
                .lockRequestId(skuStockReservationEntity.getLockRequestId())
                .build());

        insertSkuStockFlow(
                skuStockReservationEntity.getReservationId(),
                skuStockReservationEntity.getSource(),
                skuStockReservationEntity.getChannel(),
                skuStockReservationEntity.getGoodsId(),
                SkuStockFlowChangeTypeEnumVO.RESERVE,
                skuStockReservationEntity.getQuantity(),
                beforeStock.getAvailableStock(),
                beforeStock.getAvailableStock() - skuStockReservationEntity.getQuantity(),
                beforeStock.getReservedStock(),
                beforeStock.getReservedStock() + skuStockReservationEntity.getQuantity(),
                beforeStock.getSoldStock(),
                beforeStock.getSoldStock(),
                skuStockReservationEntity.getOutTradeNo()
        );
    }

    @Override
    public void bindSkuReservationOrder(String reservationId, String orderId, String teamId) {
        skuStockReservationDao.updateOrderBinding(SkuStockReservationPO.builder()
                .reservationId(reservationId)
                .orderId(orderId)
                .teamId(teamId)
                .build());
    }

    @Override
    @Transactional(timeout = 5000)
    public void confirmSkuStock(String reservationId, String bizNo) {
        SkuStockReservationPO reservation = requireReservation(reservationId);
        if ("CONFIRMED".equals(reservation.getStatus())) {
            return;
        }

        SkuStockPO beforeStock = requireSkuStock(reservation.getSource(), reservation.getChannel(), reservation.getGoodsId());
        int reservationUpdated = skuStockReservationDao.updateToConfirmed(SkuStockReservationPO.builder()
                .reservationId(reservationId)
                .build());
        if (reservationUpdated < 1 && !"REPAIRING".equals(reservation.getStatus())) {
            return;
        }

        int stockUpdated = skuStockDao.confirmStock(SkuStockPO.builder()
                .source(reservation.getSource())
                .channel(reservation.getChannel())
                .goodsId(reservation.getGoodsId())
                .reservedStock(reservation.getQuantity())
                .soldStock(reservation.getQuantity())
                .build());
        if (1 != stockUpdated) {
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        insertSkuStockFlow(
                reservation.getReservationId(),
                reservation.getSource(),
                reservation.getChannel(),
                reservation.getGoodsId(),
                SkuStockFlowChangeTypeEnumVO.CONFIRM,
                reservation.getQuantity(),
                beforeStock.getAvailableStock(),
                beforeStock.getAvailableStock(),
                beforeStock.getReservedStock(),
                beforeStock.getReservedStock() - reservation.getQuantity(),
                beforeStock.getSoldStock(),
                beforeStock.getSoldStock() + reservation.getQuantity(),
                bizNo
        );
    }

    @Override
    @Transactional(timeout = 5000)
    public void releaseReservedSkuStock(String reservationId, String bizNo) {
        SkuStockReservationPO reservation = requireReservation(reservationId);
        if ("RELEASED".equals(reservation.getStatus())) {
            return;
        }

        SkuStockPO beforeStock = requireSkuStock(reservation.getSource(), reservation.getChannel(), reservation.getGoodsId());
        int reservationUpdated = skuStockReservationDao.updateToReleasedFromReserved(SkuStockReservationPO.builder()
                .reservationId(reservationId)
                .build());
        if (reservationUpdated < 1 && !"REPAIRING".equals(reservation.getStatus())) {
            return;
        }

        int stockUpdated = skuStockDao.releaseReservedStock(SkuStockPO.builder()
                .source(reservation.getSource())
                .channel(reservation.getChannel())
                .goodsId(reservation.getGoodsId())
                .availableStock(reservation.getQuantity())
                .reservedStock(reservation.getQuantity())
                .build());
        if (1 != stockUpdated) {
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        insertSkuStockFlow(
                reservation.getReservationId(),
                reservation.getSource(),
                reservation.getChannel(),
                reservation.getGoodsId(),
                SkuStockFlowChangeTypeEnumVO.RELEASE,
                reservation.getQuantity(),
                beforeStock.getAvailableStock(),
                beforeStock.getAvailableStock() + reservation.getQuantity(),
                beforeStock.getReservedStock(),
                beforeStock.getReservedStock() - reservation.getQuantity(),
                beforeStock.getSoldStock(),
                beforeStock.getSoldStock(),
                bizNo
        );
    }

    @Override
    @Transactional(timeout = 5000)
    public void refundRestockSkuStock(String reservationId, String bizNo) {
        SkuStockReservationPO reservation = requireReservation(reservationId);
        if ("RELEASED".equals(reservation.getStatus())) {
            return;
        }

        SkuStockPO beforeStock = requireSkuStock(reservation.getSource(), reservation.getChannel(), reservation.getGoodsId());
        int reservationUpdated = skuStockReservationDao.updateToReleasedFromConfirmed(SkuStockReservationPO.builder()
                .reservationId(reservationId)
                .build());
        if (reservationUpdated < 1 && !"REPAIRING".equals(reservation.getStatus())) {
            return;
        }

        int stockUpdated = skuStockDao.refundRestock(SkuStockPO.builder()
                .source(reservation.getSource())
                .channel(reservation.getChannel())
                .goodsId(reservation.getGoodsId())
                .availableStock(reservation.getQuantity())
                .soldStock(reservation.getQuantity())
                .build());
        if (1 != stockUpdated) {
            throw new AppException(ResponseCode.UPDATE_ZERO);
        }

        insertSkuStockFlow(
                reservation.getReservationId(),
                reservation.getSource(),
                reservation.getChannel(),
                reservation.getGoodsId(),
                SkuStockFlowChangeTypeEnumVO.REFUND_RESTOCK,
                reservation.getQuantity(),
                beforeStock.getAvailableStock(),
                beforeStock.getAvailableStock() + reservation.getQuantity(),
                beforeStock.getReservedStock(),
                beforeStock.getReservedStock(),
                beforeStock.getSoldStock(),
                beforeStock.getSoldStock() - reservation.getQuantity(),
                bizNo
        );
    }

    @Override
    @Transactional(timeout = 5000)
    public void reconcileSkuStock(String source, String channel, String goodsId, Integer availableStock, Integer reservedStock, Integer soldStock, String bizNo) {
        SkuStockPO beforeStock = requireSkuStock(source, channel, goodsId);
        skuStockDao.reconcileAvailableStock(SkuStockPO.builder()
                .source(source)
                .channel(channel)
                .goodsId(goodsId)
                .availableStock(availableStock)
                .reservedStock(reservedStock)
                .soldStock(soldStock)
                .build());
        insertSkuStockFlow(
                "reconcile_" + goodsId,
                source,
                channel,
                goodsId,
                SkuStockFlowChangeTypeEnumVO.RECONCILE,
                0,
                beforeStock.getAvailableStock(),
                availableStock,
                beforeStock.getReservedStock(),
                reservedStock,
                beforeStock.getSoldStock(),
                soldStock,
                bizNo
        );
    }

    @Override
    public void updateSkuStockReservationStatus(String reservationId, String status) {
        skuStockReservationDao.updateStatus(SkuStockReservationPO.builder()
                .reservationId(reservationId)
                .status(status)
                .build());
    }

    private NotifyTask buildSettlementNotifyTask(TeamOrderEntity teamOrderEntity, NotifyConfigVO notifyConfigVO, String outTradeNo, List<String> outTradeNoList) {
        NotifyTask notifyTask = new NotifyTask();
        notifyTask.setActivityId(teamOrderEntity.getActivityId());
        notifyTask.setTeamId(teamOrderEntity.getTeamId());
        notifyTask.setNotifyCategory(TaskNotifyCategoryEnumVO.TRADE_SETTLEMENT.getCode());
        notifyTask.setNotifyType(notifyConfigVO.getNotifyType().getCode());
        notifyTask.setNotifyMQ(NotifyTypeEnumVO.MQ.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyMQ() : null);
        notifyTask.setNotifyUrl(NotifyTypeEnumVO.HTTP.equals(notifyConfigVO.getNotifyType()) ? notifyConfigVO.getNotifyUrl() : null);
        notifyTask.setNotifyCount(0);
        notifyTask.setNotifyStatus(0);
        notifyTask.setUuid(teamOrderEntity.getTeamId() + Constants.UNDERLINE + TaskNotifyCategoryEnumVO.TRADE_SETTLEMENT.getCode() + Constants.UNDERLINE + outTradeNo);
        notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
            put("teamId", teamOrderEntity.getTeamId());
            put("outTradeNoList", outTradeNoList);
        }}));
        return notifyTask;
    }

    private NotifyTask buildRefundNotifyTask(TradeRefundOrderEntity refundOrderEntity, TaskNotifyCategoryEnumVO notifyCategory, RefundTypeEnumVO refundType) {
        NotifyTask notifyTask = new NotifyTask();
        notifyTask.setActivityId(refundOrderEntity.getActivityId());
        notifyTask.setTeamId(refundOrderEntity.getTeamId());
        notifyTask.setNotifyCategory(notifyCategory.getCode());
        notifyTask.setNotifyType(NotifyTypeEnumVO.MQ.getCode());
        notifyTask.setNotifyMQ(topicTeamRefund);
        notifyTask.setNotifyCount(0);
        notifyTask.setNotifyStatus(0);
        notifyTask.setUuid(refundOrderEntity.getTeamId() + Constants.UNDERLINE + notifyCategory.getCode() + Constants.UNDERLINE + refundOrderEntity.getOrderId());
        notifyTask.setParameterJson(JSON.toJSONString(new HashMap<String, Object>() {{
            put("type", refundType.getCode());
            put("userId", refundOrderEntity.getUserId());
            put("teamId", refundOrderEntity.getTeamId());
            put("orderId", refundOrderEntity.getOrderId());
            put("outTradeNo", refundOrderEntity.getOutTradeNo());
            put("activityId", refundOrderEntity.getActivityId());
        }}));
        return notifyTask;
    }

    private NotifyTaskEntity buildNotifyTaskEntity(NotifyTask notifyTask) {
        return NotifyTaskEntity.builder()
                .activityId(notifyTask.getActivityId())
                .teamId(notifyTask.getTeamId())
                .notifyCategory(notifyTask.getNotifyCategory())
                .notifyType(notifyTask.getNotifyType())
                .notifyMQ(notifyTask.getNotifyMQ())
                .notifyUrl(notifyTask.getNotifyUrl())
                .notifyCount(notifyTask.getNotifyCount())
                .notifyStatus(notifyTask.getNotifyStatus())
                .parameterJson(notifyTask.getParameterJson())
                .uuid(notifyTask.getUuid())
                .createTime(notifyTask.getCreateTime())
                .updateTime(notifyTask.getUpdateTime())
                .build();
    }

    private SkuStockEntity buildSkuStockEntity(SkuStockPO skuStockPO) {
        if (null == skuStockPO) {
            return null;
        }
        return SkuStockEntity.builder()
                .source(skuStockPO.getSource())
                .channel(skuStockPO.getChannel())
                .goodsId(skuStockPO.getGoodsId())
                .totalStock(skuStockPO.getTotalStock())
                .availableStock(skuStockPO.getAvailableStock())
                .reservedStock(skuStockPO.getReservedStock())
                .soldStock(skuStockPO.getSoldStock())
                .status(skuStockPO.getStatus())
                .version(skuStockPO.getVersion())
                .updateTime(skuStockPO.getUpdateTime())
                .build();
    }

    private SkuStockReservationEntity buildSkuStockReservationEntity(SkuStockReservationPO reservationPO) {
        if (null == reservationPO) {
            return null;
        }
        return SkuStockReservationEntity.builder()
                .reservationId(reservationPO.getReservationId())
                .outTradeNo(reservationPO.getOutTradeNo())
                .orderId(reservationPO.getOrderId())
                .teamId(reservationPO.getTeamId())
                .userId(reservationPO.getUserId())
                .source(reservationPO.getSource())
                .channel(reservationPO.getChannel())
                .goodsId(reservationPO.getGoodsId())
                .quantity(reservationPO.getQuantity())
                .status(SkuStockReservationStatusEnumVO.valueOfCode(reservationPO.getStatus()))
                .expireTime(reservationPO.getExpireTime())
                .lockRequestId(reservationPO.getLockRequestId())
                .createTime(reservationPO.getCreateTime())
                .updateTime(reservationPO.getUpdateTime())
                .build();
    }

    private SkuStockPO requireSkuStock(String source, String channel, String goodsId) {
        SkuStockPO skuStockPO = skuStockDao.querySkuStock(SkuStockPO.builder()
                .source(source)
                .channel(channel)
                .goodsId(goodsId)
                .build());
        if (null == skuStockPO) {
            throw new AppException(ResponseCode.E0107);
        }
        return skuStockPO;
    }

    private SkuStockReservationPO requireReservation(String reservationId) {
        SkuStockReservationPO reservationPO = skuStockReservationDao.queryByReservationId(reservationId);
        if (null == reservationPO) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), "sku reservation not found");
        }
        return reservationPO;
    }

    private void insertSkuStockFlow(String reservationId,
                                    String source,
                                    String channel,
                                    String goodsId,
                                    SkuStockFlowChangeTypeEnumVO changeType,
                                    Integer quantity,
                                    Integer beforeAvailable,
                                    Integer afterAvailable,
                                    Integer beforeReserved,
                                    Integer afterReserved,
                                    Integer beforeSold,
                                    Integer afterSold,
                                    String bizNo) {
        skuStockFlowDao.insert(SkuStockFlowPO.builder()
                .flowId(UUID.randomUUID().toString().replace("-", ""))
                .reservationId(reservationId)
                .source(source)
                .channel(channel)
                .goodsId(goodsId)
                .changeType(changeType.getCode())
                .quantity(quantity)
                .beforeAvailable(beforeAvailable)
                .afterAvailable(afterAvailable)
                .beforeReserved(beforeReserved)
                .afterReserved(afterReserved)
                .beforeSold(beforeSold)
                .afterSold(afterSold)
                .bizNo(bizNo)
                .build());
    }
}


