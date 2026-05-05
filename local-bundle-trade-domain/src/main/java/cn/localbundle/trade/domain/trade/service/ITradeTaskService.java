package cn.localbundle.trade.domain.trade.service;

import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;

import java.util.List;
import java.util.Map;

/**
 * 交易通知任务服务接口，支持 MQ 和 HTTP 两种通知方式。
 */
public interface ITradeTaskService {

    /**
     * 执行待通知任务。
     */
    Map<String, Integer> execNotifyJob() throws Exception;

    /**
     * 按团队执行待通知任务。
     *
     * @param teamId 团队 ID
     */
    Map<String, Integer> execNotifyJob(String teamId) throws Exception;

    /**
     * 执行单个通知任务。
     *
     * @param notifyTaskEntity 通知任务实体
     */
    Map<String, Integer> execNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception;

    List<NotifyTaskEntity> queryNotifyTaskList(String teamId, Integer notifyStatus, String notifyCategory);

    Map<String, Integer> retryNotifyTask(String uuid, String teamId) throws Exception;

    Integer queryPendingNotifyTaskCount();
}
