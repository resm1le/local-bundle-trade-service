package cn.localbundle.trade.domain.trade.model.entity;

import cn.localbundle.trade.types.enums.ActivityStatusEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackagePlanEntity {

    /** 活动 ID。 */
    private Long activityId;
    /** 活动名称。 */
    private String activityName;
    /** 优惠 ID。 */
    private String discountId;
    /** 组队方式。 */
    private Integer groupType;
    /** 参与次数限制。 */
    private Integer takeLimitCount;
    /** 成团目标人数。 */
    private Integer target;
    /** 有效时长，单位分钟。 */
    private Integer validTime;
    /** 活动状态。 */
    private ActivityStatusEnumVO status;
    /** 活动开始时间。 */
    private Date startTime;
    /** 活动结束时间。 */
    private Date endTime;
    /** 标签规则标识。 */
    private String tagId;
    /** 标签规则范围。 */
    private String tagScope;
}
