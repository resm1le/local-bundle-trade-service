package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradePaySettlementEntity {

    /** 来源。 */
    private String source;
    /** 渠道。 */
    private String channel;
    /** 用户 ID。 */
    private String userId;
    /** 团队 ID。 */
    private String teamId;
    /** 活动 ID。 */
    private Long activityId;
    /** 外部交易单号。 */
    private String outTradeNo;
}
