package cn.localbundle.trade.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SCSkuActivityVO {

    /** 来源。 */
    private String source;
    /** 渠道。 */
    private String chanel;
    /** 活动 ID。 */
    private Long activityId;
    /** 商品 ID。 */
    private String goodsId;
}
