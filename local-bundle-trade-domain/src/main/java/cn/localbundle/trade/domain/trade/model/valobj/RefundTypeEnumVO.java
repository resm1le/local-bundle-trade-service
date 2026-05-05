package cn.localbundle.trade.domain.trade.model.valobj;

import cn.localbundle.trade.types.enums.TeamOrderStatusEnumVO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;

/**
 * 退款策略选择。
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RefundTypeEnumVO {

    UNPAID_UNLOCK("unpaid_unlock", "unpaid2RefundStrategy", "未支付未成单退款") {
        @Override
        public boolean matches(TeamOrderStatusEnumVO teamOrderStatusEnumVO, TradeOrderStatusEnumVO tradeOrderStatusEnumVO) {
            return TeamOrderStatusEnumVO.PROGRESS.equals(teamOrderStatusEnumVO)
                    && TradeOrderStatusEnumVO.CREATE.equals(tradeOrderStatusEnumVO);
        }
    },

    PAID_UNFORMED("paid_unformed", "paid2RefundStrategy", "已支付未成单退款") {
        @Override
        public boolean matches(TeamOrderStatusEnumVO teamOrderStatusEnumVO, TradeOrderStatusEnumVO tradeOrderStatusEnumVO) {
            return TeamOrderStatusEnumVO.PROGRESS.equals(teamOrderStatusEnumVO)
                    && TradeOrderStatusEnumVO.COMPLETE.equals(tradeOrderStatusEnumVO);
        }
    },

    PAID_FORMED("paid_formed", "paidTeam2RefundStrategy", "已支付已成单退款") {
        @Override
        public boolean matches(TeamOrderStatusEnumVO teamOrderStatusEnumVO, TradeOrderStatusEnumVO tradeOrderStatusEnumVO) {
            return (TeamOrderStatusEnumVO.COMPLETE.equals(teamOrderStatusEnumVO)
                    || TeamOrderStatusEnumVO.COMPLETE_FAIL.equals(teamOrderStatusEnumVO))
                    && TradeOrderStatusEnumVO.COMPLETE.equals(tradeOrderStatusEnumVO);
        }
    };

    private String code;
    private String strategy;
    private String info;

    public abstract boolean matches(TeamOrderStatusEnumVO teamOrderStatusEnumVO, TradeOrderStatusEnumVO tradeOrderStatusEnumVO);

    public static RefundTypeEnumVO getRefundStrategy(TeamOrderStatusEnumVO teamOrderStatusEnumVO, TradeOrderStatusEnumVO tradeOrderStatusEnumVO) {
        return Arrays.stream(values())
                .filter(refundType -> refundType.matches(teamOrderStatusEnumVO, tradeOrderStatusEnumVO))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "未找到匹配的退款策略 teamOrderStatus=" + teamOrderStatusEnumVO + ", tradeOrderStatus=" + tradeOrderStatusEnumVO));
    }

    public static RefundTypeEnumVO getRefundTypeEnumVOByCode(String code) {
        switch (code) {
            case "unpaid_unlock":
                return UNPAID_UNLOCK;
            case "paid_unformed":
                return PAID_UNFORMED;
            case "paid_formed":
                return PAID_FORMED;
            default:
                throw new RuntimeException("未知退款策略编码 " + code);
        }
    }

}
