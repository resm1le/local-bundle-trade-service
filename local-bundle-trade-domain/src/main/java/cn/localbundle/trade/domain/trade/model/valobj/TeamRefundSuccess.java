package cn.localbundle.trade.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 团队退款成功消息体。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamRefundSuccess {

    /** 退款类型。 */
    private String type;

    /** 用户 ID。 */
    private String userId;

    /** 团队 ID。 */
    private String teamId;

    /** 活动 ID。 */
    private Long activityId;

    /** 订单 ID。 */
    private String orderId;

    /** 外部交易单号。 */
    private String outTradeNo;
}
