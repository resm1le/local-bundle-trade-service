package cn.localbundle.trade.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamOrderPO {

    /** 主键 */
    private Long id;
    /** 组队单元 ID */
    private String teamId;
    /** 套餐方案 ID */
    private Long activityId;
    /** 来源 */
    private String source;
    /** 渠道 */
    private String channel;
    /** 原价 */
    private BigDecimal originalPrice;
    /** 优惠金额 */
    private BigDecimal deductionPrice;
    /** 支付金额 */
    private BigDecimal payPrice;
    /** 成单目标人数 */
    private Integer targetCount;
    /** 已成单人数 */
    private Integer completeCount;
    /** 已锁定人数 */
    private Integer lockCount;
    /** 团队单状态 */
    private Integer status;
    /** 有效开始时间 */
    private Date validStartTime;
    /** 有效结束时间 */
    private Date validEndTime;
    /** 通知类型 */
    private String notifyType;
    /** 通知地址 */
    private String notifyUrl;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

}
