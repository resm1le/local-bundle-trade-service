package cn.localbundle.trade.infrastructure.adapter.repository;

import cn.localbundle.trade.domain.activity.adapter.repository.IActivityRepository;
import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.activity.model.valobj.DiscountTypeEnum;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.model.valobj.SCSkuActivityVO;
import cn.localbundle.trade.domain.activity.model.valobj.SkuVO;
import cn.localbundle.trade.domain.activity.model.valobj.TeamStatisticVO;
import cn.localbundle.trade.infrastructure.dao.IPackageDiscountDao;
import cn.localbundle.trade.infrastructure.dao.IPackagePlanDao;
import cn.localbundle.trade.infrastructure.dao.ISCSkuActivityDao;
import cn.localbundle.trade.infrastructure.dao.ISkuDao;
import cn.localbundle.trade.infrastructure.dao.ITeamOrderDao;
import cn.localbundle.trade.infrastructure.dao.ITeamOrderItemDao;
import cn.localbundle.trade.infrastructure.dao.po.PackageDiscountPO;
import cn.localbundle.trade.infrastructure.dao.po.PackagePlanPO;
import cn.localbundle.trade.infrastructure.dao.po.SCSkuActivity;
import cn.localbundle.trade.infrastructure.dao.po.Sku;
import cn.localbundle.trade.infrastructure.dao.po.TeamOrderItemPO;
import cn.localbundle.trade.infrastructure.dao.po.TeamOrderPO;
import cn.localbundle.trade.infrastructure.dcc.DCCService;
import cn.localbundle.trade.infrastructure.redis.IRedisService;
import org.redisson.api.RBitSet;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class ActivityRepository extends AbstractRepository implements IActivityRepository {

    @Resource
    private IPackagePlanDao packagePlanDao;
    @Resource
    private IPackageDiscountDao discountDao;
    @Resource
    private ISkuDao skuDao;
    @Resource
    private ISCSkuActivityDao skuActivityDao;
    @Resource
    private IRedisService redisService;
    @Resource
    private DCCService dccService;
    @Resource
    private ITeamOrderDao teamOrderDao;
    @Resource
    private ITeamOrderItemDao teamOrderItemDao;

    @Override
    public PackagePlanDiscountVO queryPackagePlanDiscountVO(Long activityId) {
        PackagePlanPO packagePlanRes = getFromCacheOrDb(
                PackagePlanPO.cacheRedisKey(activityId),
                () -> packagePlanDao.queryValidPackagePlanByActivityId(activityId)
        );
        if (null == packagePlanRes) {
            return null;
        }

        String discountId = packagePlanRes.getDiscountId();
        PackageDiscountPO discountRecord = getFromCacheOrDb(
                PackageDiscountPO.cacheRedisKey(discountId),
                () -> discountDao.queryPackageDiscountByDiscountId(discountId)
        );
        if (null == discountRecord) {
            return null;
        }

        PackagePlanDiscountVO.PackageDiscount packageDiscount = PackagePlanDiscountVO.PackageDiscount.builder()
                .discountName(discountRecord.getDiscountName())
                .discountDesc(discountRecord.getDiscountDesc())
                .discountType(DiscountTypeEnum.get(discountRecord.getDiscountType()))
                .marketPlan(discountRecord.getMarketPlan())
                .marketExpr(discountRecord.getMarketExpr())
                .tagId(discountRecord.getTagId())
                .build();

        return PackagePlanDiscountVO.builder()
                .activityId(packagePlanRes.getActivityId())
                .activityName(packagePlanRes.getActivityName())
                .packageDiscount(packageDiscount)
                .groupType(packagePlanRes.getGroupType())
                .takeLimitCount(packagePlanRes.getTakeLimitCount())
                .target(packagePlanRes.getTarget())
                .validTime(packagePlanRes.getValidTime())
                .status(packagePlanRes.getStatus())
                .startTime(packagePlanRes.getStartTime())
                .endTime(packagePlanRes.getEndTime())
                .tagId(packagePlanRes.getTagId())
                .tagScope(packagePlanRes.getTagScope())
                .build();
    }

    @Override
    public SkuVO querySkuByGoodsId(String goodsId) {
        Sku sku = skuDao.querySkuByGoodsId(goodsId);
        if (null == sku) {
            return null;
        }
        return SkuVO.builder()
                .goodsId(sku.getGoodsId())
                .goodsName(sku.getGoodsName())
                .originalPrice(sku.getOriginalPrice())
                .build();
    }

    @Override
    public SCSkuActivityVO querySCSkuActivityBySCGoodsId(String source, String channel, String goodsId) {
        SCSkuActivity request = new SCSkuActivity();
        request.setSource(source);
        request.setChannel(channel);
        request.setGoodsId(goodsId);

        SCSkuActivity scSkuActivity = skuActivityDao.querySCSkuActivityBySCGoodsId(request);
        if (null == scSkuActivity) {
            return null;
        }

        return SCSkuActivityVO.builder()
                .source(scSkuActivity.getSource())
                .chanel(scSkuActivity.getChannel())
                .activityId(scSkuActivity.getActivityId())
                .goodsId(scSkuActivity.getGoodsId())
                .build();
    }

    @Override
    public boolean isTagCrowdRange(String tagId, String userId) {
        RBitSet bitSet = redisService.getBitSet(tagId);
        if (!bitSet.isExists()) {
            return true;
        }
        return bitSet.get(redisService.getIndexFromUserId(userId));
    }

    @Override
    public boolean downgradeSwitch() {
        return dccService.isDowngradeSwitch();
    }

    @Override
    public boolean cutRange(String userId) {
        return dccService.isCutRange(userId);
    }

    @Override
    public List<UserTeamOrderDetailEntity> queryInProgressUserTeamOrderDetailListByOwner(Long activityId, String userId, Integer ownerCount) {
        TeamOrderItemPO request = new TeamOrderItemPO();
        request.setActivityId(activityId);
        request.setUserId(userId);
        request.setCount(ownerCount);
        List<TeamOrderItemPO> orderLists = teamOrderItemDao.queryInProgressTeamOrderItemsByUserId(request);
        return buildUserTeamOrderDetailList(orderLists, true);
    }

    @Override
    public List<UserTeamOrderDetailEntity> queryInProgressUserTeamOrderDetailListByRandom(Long activityId, String userId, Integer randomCount) {
        TeamOrderItemPO request = new TeamOrderItemPO();
        request.setActivityId(activityId);
        request.setUserId(userId);
        request.setCount(randomCount * 2);
        List<TeamOrderItemPO> orderLists = teamOrderItemDao.queryInProgressTeamOrderItemsByRandom(request);
        if (null == orderLists || orderLists.isEmpty()) {
            return null;
        }

        if (orderLists.size() > randomCount) {
            Collections.shuffle(orderLists);
            orderLists = orderLists.subList(0, randomCount);
        }

        return buildUserTeamOrderDetailList(orderLists, false);
    }

    @Override
    public TeamStatisticVO queryTeamStatisticByActivityId(Long activityId) {
        List<TeamOrderItemPO> orderLists = teamOrderItemDao.queryInProgressTeamOrderItemsByActivityId(activityId);
        if (null == orderLists || orderLists.isEmpty()) {
            return TeamStatisticVO.builder()
                    .allTeamCount(0)
                    .allTeamCompleteCount(0)
                    .allTeamUserCount(0)
                    .build();
        }

        Set<String> teamIds = orderLists.stream()
                .map(TeamOrderItemPO::getTeamId)
                .filter(teamId -> null != teamId && !teamId.isEmpty())
                .collect(Collectors.toSet());

        Integer allTeamCount = teamOrderDao.queryAllTeamCount(teamIds);
        Integer allTeamCompleteCount = teamOrderDao.queryAllTeamCompleteCount(teamIds);
        Integer allTeamUserCount = teamOrderDao.queryAllUserCount(teamIds);

        return TeamStatisticVO.builder()
                .allTeamCount(allTeamCount)
                .allTeamCompleteCount(allTeamCompleteCount)
                .allTeamUserCount(allTeamUserCount)
                .build();
    }

    private List<UserTeamOrderDetailEntity> buildUserTeamOrderDetailList(List<TeamOrderItemPO> orderLists, boolean withOutTradeNo) {
        if (null == orderLists || orderLists.isEmpty()) {
            return null;
        }

        Set<String> teamIds = orderLists.stream()
                .map(TeamOrderItemPO::getTeamId)
                .filter(teamId -> null != teamId && !teamId.isEmpty())
                .collect(Collectors.toSet());

        List<TeamOrderPO> teamOrders = teamOrderDao.queryAvailableTeamOrdersByTeamIds(teamIds);
        if (null == teamOrders || teamOrders.isEmpty()) {
            return null;
        }

        Map<String, TeamOrderPO> teamOrderMap = teamOrders.stream()
                .collect(Collectors.toMap(TeamOrderPO::getTeamId, order -> order));

        List<UserTeamOrderDetailEntity> result = new ArrayList<>();
        for (TeamOrderItemPO orderList : orderLists) {
            TeamOrderPO teamOrder = teamOrderMap.get(orderList.getTeamId());
            if (null == teamOrder) {
                continue;
            }

            UserTeamOrderDetailEntity.UserTeamOrderDetailEntityBuilder builder = UserTeamOrderDetailEntity.builder()
                    .userId(orderList.getUserId())
                    .teamId(teamOrder.getTeamId())
                    .activityId(teamOrder.getActivityId())
                    .targetCount(teamOrder.getTargetCount())
                    .completeCount(teamOrder.getCompleteCount())
                    .lockCount(teamOrder.getLockCount())
                    .validStartTime(teamOrder.getValidStartTime())
                    .validEndTime(teamOrder.getValidEndTime());

            if (withOutTradeNo) {
                builder.outTradeNo(orderList.getOutTradeNo());
            }

            result.add(builder.build());
        }
        return result;
    }
}
