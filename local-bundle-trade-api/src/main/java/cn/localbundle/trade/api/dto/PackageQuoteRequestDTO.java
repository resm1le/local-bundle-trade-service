package cn.localbundle.trade.api.dto;

import lombok.Data;

/**
 * @create 2025-02-02 12:19
 */
@Data
public class PackageQuoteRequestDTO {

    // 用户 ID
    private String userId;
    // 来源
    private String source;
    // 渠道
    private String channel;
    // 套餐 SKU ID
    private String goodsId;

}


