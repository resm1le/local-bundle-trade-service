package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 退款执行结果。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeRefundBehaviorEntity {

    /**
     * 用户 ID。
     */
    private String userId;

    /**
     * 订单 ID。
     */
    private String orderId;

    /**
     * 团队 ID。
     */
    private String teamId;

    /**
     * 退款行为结果。
     */
    private TradeRefundBehaviorEnum tradeRefundBehaviorEnum;

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public enum TradeRefundBehaviorEnum {

        SUCCESS("success", "成功"),
        REPEAT("repeat", "重复退款"),
        FAIL("fail", "失败"),

        ;

        private String code;
        private String info;
    }
}
