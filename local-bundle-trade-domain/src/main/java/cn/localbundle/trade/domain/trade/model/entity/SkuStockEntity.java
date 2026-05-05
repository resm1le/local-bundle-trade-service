package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkuStockEntity {

    private String source;
    private String channel;
    private String goodsId;
    private Integer totalStock;
    private Integer availableStock;
    private Integer reservedStock;
    private Integer soldStock;
    private Integer status;
    private Long version;
    private Date updateTime;

}
