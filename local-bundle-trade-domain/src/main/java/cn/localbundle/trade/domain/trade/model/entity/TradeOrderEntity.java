package cn.localbundle.trade.domain.trade.model.entity;

import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeOrderEntity {

    /** 团队 ID。 */
    private String teamId;
    /** 订单 ID。 */
    private String orderId;
    /** 原始价格。 */
    private BigDecimal originalPrice;
    /** 抵扣金额。 */
    private BigDecimal deductionPrice;
    /** 支付金额。 */
    private BigDecimal payPrice;
    /** 交易订单状态。 */
    private TradeOrderStatusEnumVO tradeOrderStatusEnumVO;
    private String skuReservationId;
    private String source;
    private String channel;
    private String goodsId;
    private Long activityId;
    private String outTradeNo;
    private java.util.Date outTradeTime;
}
