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
public class SkuStockDelayMessage {

    private String reservationId;
    private String outTradeNo;
    private String source;
    private String channel;
    private String goodsId;
    private Date expireTime;

}
