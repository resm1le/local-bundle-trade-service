package cn.localbundle.trade.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 通知任务分类。
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum TaskNotifyCategoryEnumVO {

    TRADE_SETTLEMENT("trade_settlement", "结算通知"),
    TRADE_UNPAID2REFUND("trade_unpaid2refund", "未支付未成单退款通知"),
    TRADE_PAID2REFUND("trade_paid2refund", "已支付未成单退款通知"),
    TRADE_PAID_TEAM2REFUND("trade_paid_team2refund", "已支付已成单退款通知");

    private String code;
    private String info;

    public static TaskNotifyCategoryEnumVO getByCode(String code) {
        for (TaskNotifyCategoryEnumVO enumVO : values()) {
            if (enumVO.getCode().equals(code)) {
                return enumVO;
            }
        }
        throw new RuntimeException("未知通知任务分类 " + code);
    }

}
