package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @create 2025-01-25 09:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeLockRuleCommandEntity {

    /** 鐢ㄦ埛ID */
    private String userId;
    /** 娲诲姩ID */
    private Long activityId;
    /** 缁勯槦ID */
    private String teamId;
    private String source;
    private String channel;
    private String goodsId;
    private String outTradeNo;

}

