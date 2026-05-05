package cn.localbundle.trade.domain.trade.model.aggregate;

import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySuccessEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamOrderSettlementAggregate {

    /** 用户实体。 */
    private UserEntity userEntity;
    /** 团队订单实体。 */
    private TeamOrderEntity teamOrderEntity;
    /** 支付成功实体。 */
    private TradePaySuccessEntity tradePaySuccessEntity;
}
