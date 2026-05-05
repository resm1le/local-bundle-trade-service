package cn.localbundle.trade.domain.activity.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackageQuoteRequestEntity {

    /** 活动 ID。 */
    private Long activityId;
    /** 用户 ID。 */
    private String userId;
    /** 商品 ID。 */
    private String goodsId;
    /** 来源。 */
    private String source;
    /** 渠道。 */
    private String channel;
}
