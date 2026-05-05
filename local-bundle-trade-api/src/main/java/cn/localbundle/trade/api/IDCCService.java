package cn.localbundle.trade.api;

import cn.localbundle.trade.api.response.Response;

/**
 */
public interface IDCCService {

    Response<Boolean> updateConfig(String key, String value);

}

