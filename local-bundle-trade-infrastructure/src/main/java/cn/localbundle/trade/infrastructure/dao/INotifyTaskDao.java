package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.NotifyTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @create 2025-01-26 18:23
 */
@Mapper
public interface INotifyTaskDao {

    void insert(NotifyTask notifyTask);

    List<NotifyTask> queryUnExecutedNotifyTaskList();

    NotifyTask queryUnExecutedNotifyTaskByTeamId(String teamId);

    List<NotifyTask> queryNotifyTaskList(@Param("teamId") String teamId, @Param("notifyStatus") Integer notifyStatus, @Param("notifyCategory") String notifyCategory);

    NotifyTask queryNotifyTaskByUuid(String uuid);

    List<NotifyTask> queryRetryNotifyTaskList(String teamId);

    Integer queryPendingNotifyTaskCount();

    int updateNotifyTaskStatusSuccess(NotifyTask notifyTask);

    int updateNotifyTaskStatusError(NotifyTask notifyTask);

    int updateNotifyTaskStatusRetry(NotifyTask notifyTask);

}

