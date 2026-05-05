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
public class SkuStockFlowPO {

    private Long id;
    private String flowId;
    private String reservationId;
    private String source;
    private String channel;
    private String goodsId;
    private String changeType;
    private Integer quantity;
    private Integer beforeAvailable;
    private Integer afterAvailable;
    private Integer beforeReserved;
    private Integer afterReserved;
    private Integer beforeSold;
    private Integer afterSold;
    private String bizNo;
    private Date createTime;
}
