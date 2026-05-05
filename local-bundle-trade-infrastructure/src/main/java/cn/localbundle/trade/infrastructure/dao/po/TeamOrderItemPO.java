package cn.localbundle.trade.infrastructure.dao.po;

import cn.localbundle.trade.infrastructure.dao.po.base.Page;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamOrderItemPO extends Page {

    /** 主键 */
    private Long id;
    /** 用户 ID */
    private String userId;
    /** 组队单元 ID */
    private String teamId;
    /** 订单 ID */
    private String orderId;
    /** 套餐方案 ID */
    private Long activityId;
    /** 锁单开始时间 */
    private Date startTime;
    /** 锁单失效时间 */
    private Date endTime;
    /** 套餐 SKU ID */
    private String goodsId;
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
    /** 订单状态 */
    private Integer status;
    /** 外部交易单号 */
    private String outTradeNo;
    /** 外部交易完成时间 */
    private Date outTradeTime;
    private String skuReservationId;
    /** 幂等业务键 */
    private String bizId;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

}
