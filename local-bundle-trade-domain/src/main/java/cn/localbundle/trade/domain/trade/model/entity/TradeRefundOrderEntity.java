package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退款订单实体。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeRefundOrderEntity {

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
    private String skuReservationId;
    private String source;
    private String channel;
    private String goodsId;
}
