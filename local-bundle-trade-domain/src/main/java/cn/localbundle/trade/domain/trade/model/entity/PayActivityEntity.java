package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayActivityEntity {

    /** 团队 ID。 */
    private String teamId;
    /** 活动 ID。 */
    private Long activityId;
    /** 活动名称。 */
    private String activityName;
    /** 活动开始时间。 */
    private Date startTime;
    /** 活动结束时间。 */
    private Date endTime;
    /** 有效时长，单位分钟。 */
    private Integer validTime;
    /** 成团目标人数。 */
    private Integer targetCount;
}
