package cn.localbundle.trade.domain.trade.adapter.port;

import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;

/**
 * @create 2025-01-31 10:38
 */
public interface ITradePort {

    String dispatchNotifyTask(NotifyTaskEntity notifyTask) throws Exception;

}

