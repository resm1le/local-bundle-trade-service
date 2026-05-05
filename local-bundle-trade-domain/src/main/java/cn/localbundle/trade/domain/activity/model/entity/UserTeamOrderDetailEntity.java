package cn.localbundle.trade.domain.activity.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserTeamOrderDetailEntity {

    /** 用户 ID。 */
    private String userId;
    /** 团队 ID。 */
    private String teamId;
    /** 活动 ID。 */
    private Long activityId;
    /** 目标人数。 */
    private Integer targetCount;
    /** 已完成人数。 */
    private Integer completeCount;
    /** 已锁定人数。 */
    private Integer lockCount;
    /** 团队开始时间。 */
    private Date validStartTime;
    /** 团队结束时间。 */
    private Date validEndTime;
    /** 外部交易单号。 */
    private String outTradeNo;
    /** 来源。 */
    private String source;
    /** 渠道。 */
    private String channel;
    private String skuReservationId;
}
