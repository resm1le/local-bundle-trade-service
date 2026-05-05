package cn.localbundle.trade.api;

import cn.localbundle.trade.api.dto.PackageQuoteRequestDTO;
import cn.localbundle.trade.api.dto.PackageQuoteResponseDTO;
import cn.localbundle.trade.api.response.Response;

public interface IDealIndexService {

    /**
     * 预览套餐报价。
     *
     * @param goodsMarketRequestDTO 报价请求参数
     * @return 报价预览结果
     */
    Response<PackageQuoteResponseDTO> previewPackageQuote(PackageQuoteRequestDTO goodsMarketRequestDTO);
}
