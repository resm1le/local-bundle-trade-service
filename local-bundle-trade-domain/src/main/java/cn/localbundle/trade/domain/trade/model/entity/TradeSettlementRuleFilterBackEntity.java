package cn.localbundle.trade.domain.trade.model.entity;

import cn.localbundle.trade.domain.trade.model.valobj.NotifyConfigVO;
import cn.localbundle.trade.types.enums.TeamOrderStatusEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeSettlementRuleFilterBackEntity {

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
    /** 团队状态。 */
    private TeamOrderStatusEnumVO status;
    /** 团队开始时间。 */
    private Date validStartTime;
    /** 团队结束时间。 */
    private Date validEndTime;
    /** 通知配置。 */
    private NotifyConfigVO notifyConfigVO;
    private String skuReservationId;
}
