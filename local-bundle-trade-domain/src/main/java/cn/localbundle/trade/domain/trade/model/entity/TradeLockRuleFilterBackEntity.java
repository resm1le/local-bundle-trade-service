package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeLockRuleFilterBackEntity {

    /** 用户已参与当前活动的订单数。 */
    private Integer userTakeOrderCount;

    /** 恢复团队库存使用的缓存 key。 */
    private String recoveryTeamStockKey;
    private String skuReservationId;
    private String skuStockKey;
}
