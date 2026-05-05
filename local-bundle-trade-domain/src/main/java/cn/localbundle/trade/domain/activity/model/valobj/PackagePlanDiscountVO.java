package cn.localbundle.trade.domain.activity.model.valobj;

import cn.localbundle.trade.types.common.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackagePlanDiscountVO {

    /** 活动 ID。 */
    private Long activityId;
    /** 活动名称。 */
    private String activityName;
    /** 来源。 */
    private String source;
    /** 渠道。 */
    private String channel;
    /** 商品 ID。 */
    private String goodsId;
    /** 优惠配置。 */
    private PackageDiscount packageDiscount;
    /** 组队方式。 */
    private Integer groupType;
    /** 参与次数限制。 */
    private Integer takeLimitCount;
    /** 成团目标人数。 */
    private Integer target;
    /** 有效时长，单位分钟。 */
    private Integer validTime;
    /** 活动状态。 */
    private Integer status;
    /** 活动开始时间。 */
    private Date startTime;
    /** 活动结束时间。 */
    private Date endTime;
    /** 标签规则标识。 */
    private String tagId;
    /** 标签规则范围。 */
    private String tagScope;

    /**
     * 判断当前活动是否对用户可见。
     * 未配置标签范围时默认可见。
     */
    public boolean isVisible() {
        if (StringUtils.isBlank(this.tagScope)) {
            return TagScopeEnumVO.VISIBLE.getAllow();
        }
        String[] split = this.tagScope.split(Constants.SPLIT);
        if (split.length > 0 && Objects.equals(split[0], "1") && StringUtils.isNotBlank(split[0])) {
            return TagScopeEnumVO.VISIBLE.getRefuse();
        }
        return TagScopeEnumVO.VISIBLE.getAllow();
    }

    /**
     * 判断当前活动是否允许参与。
     * 未配置标签范围时默认允许参与。
     */
    public boolean isEnable() {
        if (StringUtils.isBlank(this.tagScope)) {
            return TagScopeEnumVO.VISIBLE.getAllow();
        }
        String[] split = this.tagScope.split(Constants.SPLIT);
        if (split.length == 2 && Objects.equals(split[1], "2") && StringUtils.isNotBlank(split[1])) {
            return TagScopeEnumVO.ENABLE.getRefuse();
        }
        if (split.length == 1 && Objects.equals(split[0], "2")) {
            return TagScopeEnumVO.ENABLE.getRefuse();
        }
        return TagScopeEnumVO.ENABLE.getAllow();
    }

    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PackageDiscount {
        /** 折扣标题。 */
        private String discountName;

        /** 折扣描述。 */
        private String discountDesc;

        /** 折扣类型，支持 base 和 tag。 */
        private DiscountTypeEnum discountType;

        /** 营销计划，如 ZJ、MJ、N 元购。 */
        private String marketPlan;

        /** 营销表达式。 */
        private String marketExpr;

        /** 标签优惠使用的标签 ID。 */
        private String tagId;
    }
}
