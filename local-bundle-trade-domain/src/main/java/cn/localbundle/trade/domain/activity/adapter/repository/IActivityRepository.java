package cn.localbundle.trade.domain.activity.adapter.repository;

import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.model.valobj.SCSkuActivityVO;
import cn.localbundle.trade.domain.activity.model.valobj.SkuVO;
import cn.localbundle.trade.domain.activity.model.valobj.TeamStatisticVO;

import java.util.List;

/**
 * @create 2024-12-21 10:06
 */
public interface IActivityRepository {

    PackagePlanDiscountVO queryPackagePlanDiscountVO(Long activityId);

    SkuVO querySkuByGoodsId(String goodsId);

    SCSkuActivityVO querySCSkuActivityBySCGoodsId(String source, String channel, String goodsId);

    boolean isTagCrowdRange(String tagId, String userId);

    boolean downgradeSwitch();

    boolean cutRange(String userId);

    List<UserTeamOrderDetailEntity> queryInProgressUserTeamOrderDetailListByOwner(Long activityId, String userId, Integer ownerCount);

    List<UserTeamOrderDetailEntity> queryInProgressUserTeamOrderDetailListByRandom(Long activityId, String userId, Integer randomCount);

    TeamStatisticVO queryTeamStatisticByActivityId(Long activityId);

}


