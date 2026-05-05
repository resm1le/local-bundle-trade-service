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
public class PackagePlanPO {

    /** 主键 */
    private Long id;
    /** 套餐方案 ID */
    private Long activityId;
    /** 套餐方案名称 */
    private String activityName;
    /** 套餐优惠 ID */
    private String discountId;
    /** 组队类型 */
    private Integer groupType;
    /** 单用户限购次数 */
    private Integer takeLimitCount;
    /** 成单目标人数 */
    private Integer target;
    /** 订单有效时长（分钟） */
    private Integer validTime;
    /** 方案状态 */
    private Integer status;
    /** 生效开始时间 */
    private Date startTime;
    /** 生效结束时间 */
    private Date endTime;
    /** 标签 ID */
    private String tagId;
    /** 标签范围 */
    private String tagScope;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    public static String cacheRedisKey(Long activityId) {
        return "local_bundle_trade_cn.localbundle.trade.infrastructure.dao.po.PackagePlanPO_" + activityId;
    }

}
