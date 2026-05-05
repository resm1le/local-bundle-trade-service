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
public class SkuStockPO {

    private Long id;
    private String source;
    private String channel;
    private String goodsId;
    private Integer totalStock;
    private Integer availableStock;
    private Integer reservedStock;
    private Integer soldStock;
    private Integer status;
    private Long version;
    private Date createTime;
    private Date updateTime;
}
