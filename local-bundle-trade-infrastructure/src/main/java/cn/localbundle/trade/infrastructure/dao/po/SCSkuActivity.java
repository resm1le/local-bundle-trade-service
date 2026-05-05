package cn.localbundle.trade.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SCSkuActivity {

    /** 主键 ID。 */
    private Long id;
    /** 来源。 */
    private String source;
    /** 渠道。 */
    private String channel;
    /** 活动 ID。 */
    private Long activityId;
    /** 商品 ID。 */
    private String goodsId;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
}
