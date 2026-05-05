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
public class PackageDiscountPO {

    /** 主键 */
    private Long id;
    /** 套餐优惠 ID */
    private String discountId;
    /** 优惠名称 */
    private String discountName;
    /** 优惠说明 */
    private String discountDesc;
    /** 优惠类型 */
    private Integer discountType;
    /** 报价规则方案 */
    private String marketPlan;
    /** 报价规则表达式 */
    private String marketExpr;
    /** 标签 ID */
    private String tagId;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    public static String cacheRedisKey(String discountId) {
        return "local_bundle_trade_cn.localbundle.trade.infrastructure.dao.po.PackageDiscountPO_" + discountId;
    }

}
