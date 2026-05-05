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
public class SkuStockReservationPO {

    private Long id;
    private String reservationId;
    private String outTradeNo;
    private String orderId;
    private String teamId;
    private String userId;
    private String source;
    private String channel;
    private String goodsId;
    private Integer quantity;
    private String status;
    private Date expireTime;
    private String lockRequestId;
    private Date createTime;
    private Date updateTime;
}
