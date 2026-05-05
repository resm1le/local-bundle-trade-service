package cn.localbundle.trade.domain.trade.model.aggregate;

import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamProgressVO;
import cn.localbundle.trade.types.enums.TeamOrderStatusEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 团队退款聚合对象。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamOrderRefundAggregate {

    /** 退款订单实体。 */
    private TradeRefundOrderEntity tradeRefundOrderEntity;

    /** 团队进度。 */
    private TeamProgressVO teamProgress;

    /** 团队状态。 */
    private TeamOrderStatusEnumVO teamOrderStatusEnumVO;

    public static TeamOrderRefundAggregate buildUnpaid2RefundAggregate(TradeRefundOrderEntity tradeRefundOrderEntity, Integer lockCount) {
        TeamOrderRefundAggregate teamOrderRefundAggregate = new TeamOrderRefundAggregate();
        teamOrderRefundAggregate.setTradeRefundOrderEntity(tradeRefundOrderEntity);
        teamOrderRefundAggregate.setTeamProgress(
                TeamProgressVO.builder()
                        .lockCount(lockCount)
                        .build());

        return teamOrderRefundAggregate;
    }

    public static TeamOrderRefundAggregate buildPaid2RefundAggregate(TradeRefundOrderEntity tradeRefundOrderEntity,
                                                                     Integer lockCount,
                                                                     Integer completeCount) {
        TeamOrderRefundAggregate teamOrderRefundAggregate = new TeamOrderRefundAggregate();
        teamOrderRefundAggregate.setTradeRefundOrderEntity(tradeRefundOrderEntity);
        teamOrderRefundAggregate.setTeamProgress(
                TeamProgressVO.builder()
                        .lockCount(lockCount)
                        .completeCount(completeCount)
                        .build());

        return teamOrderRefundAggregate;
    }

    public static TeamOrderRefundAggregate buildPaidTeam2RefundAggregate(TradeRefundOrderEntity tradeRefundOrderEntity,
                                                                         Integer lockCount,
                                                                         Integer completeCount,
                                                                         TeamOrderStatusEnumVO teamOrderStatusEnumVO) {
        TeamOrderRefundAggregate teamOrderRefundAggregate = new TeamOrderRefundAggregate();
        teamOrderRefundAggregate.setTradeRefundOrderEntity(tradeRefundOrderEntity);
        teamOrderRefundAggregate.setTeamProgress(
                TeamProgressVO.builder()
                        .lockCount(lockCount)
                        .completeCount(completeCount)
                        .build());
        teamOrderRefundAggregate.setTeamOrderStatusEnumVO(teamOrderStatusEnumVO);

        return teamOrderRefundAggregate;
    }
}
