package cn.localbundle.trade.domain.activity.service.trial.thread;

import cn.localbundle.trade.domain.activity.adapter.repository.IActivityRepository;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.model.valobj.SCSkuActivityVO;

import java.util.concurrent.Callable;

public class QueryPackagePlanDiscountVOThreadTask implements Callable<PackagePlanDiscountVO> {

    /** 活动 ID。 */
    private final Long activityId;

    /** 来源。 */
    private final String source;

    /** 渠道。 */
    private final String channel;

    /** 商品 ID。 */
    private final String goodsId;

    /** 活动仓储接口。 */
    private final IActivityRepository activityRepository;

    public QueryPackagePlanDiscountVOThreadTask(Long activityId, String source, String channel, String goodsId, IActivityRepository activityRepository) {
        this.activityId = activityId;
        this.source = source;
        this.channel = channel;
        this.goodsId = goodsId;
        this.activityRepository = activityRepository;
    }

    @Override
    public PackagePlanDiscountVO call() throws Exception {
        // 优先使用显式传入的活动 ID。
        Long availableActivityId = activityId;
        if (null == activityId) {
            // 未传活动 ID 时，先根据渠道商品映射活动。
            SCSkuActivityVO scSkuActivityVO = activityRepository.querySCSkuActivityBySCGoodsId(source, channel, goodsId);
            if (null == scSkuActivityVO) {
                return null;
            }
            availableActivityId = scSkuActivityVO.getActivityId();
        }
        return activityRepository.queryPackagePlanDiscountVO(availableActivityId);
    }
}
