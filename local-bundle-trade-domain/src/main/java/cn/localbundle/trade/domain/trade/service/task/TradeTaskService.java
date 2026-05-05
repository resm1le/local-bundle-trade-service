package cn.localbundle.trade.domain.trade.service.task;

import cn.localbundle.trade.domain.trade.adapter.port.ITradePort;
import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.service.ITradeTaskService;
import cn.localbundle.trade.types.enums.NotifyTaskHTTPEnumVO;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Service
public class TradeTaskService implements ITradeTaskService {

    @Resource
    private ITradeRepository repository;
    @Resource
    private ITradePort port;
    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    @Override
    public Map<String, Integer> execNotifyJob() throws Exception {
        log.info("execute notify task job");
        List<NotifyTaskEntity> notifyTaskEntityList = repository.queryUnExecutedNotifyTaskList();
        return execNotifyJob(notifyTaskEntityList);
    }

    @Override
    public Map<String, Integer> execNotifyJob(String teamId) throws Exception {
        log.info("execute notify task job by teamId:{}", teamId);
        List<NotifyTaskEntity> notifyTaskEntityList = repository.queryUnExecutedNotifyTaskList(teamId);
        return execNotifyJob(notifyTaskEntityList);
    }

    @Override
    public Map<String, Integer> execNotifyJob(NotifyTaskEntity notifyTaskEntity) throws Exception {
        log.info("execute notify task job by entity:{}", JSON.toJSONString(notifyTaskEntity));
        return execNotifyJob(Collections.singletonList(notifyTaskEntity));
    }

    @Override
    public List<NotifyTaskEntity> queryNotifyTaskList(String teamId, Integer notifyStatus, String notifyCategory) {
        return repository.queryNotifyTaskList(teamId, notifyStatus, notifyCategory);
    }

    @Override
    public Map<String, Integer> retryNotifyTask(String uuid, String teamId) throws Exception {
        List<NotifyTaskEntity> retryTaskList = new ArrayList<>();
        if (StringUtils.isNotBlank(uuid)) {
            NotifyTaskEntity notifyTaskEntity = repository.queryNotifyTaskByUuid(uuid);
            if (null == notifyTaskEntity) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "notify task does not exist");
            }
            if (!isRetryableStatus(notifyTaskEntity.getNotifyStatus())) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "notify task status must be retry or error");
            }
            retryTaskList.add(notifyTaskEntity);
        } else {
            retryTaskList = repository.queryRetryNotifyTaskList(teamId);
            if (retryTaskList.isEmpty()) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "no retryable notify task found for the team");
            }
        }
        return execNotifyJob(retryTaskList);
    }

    @Override
    public Integer queryPendingNotifyTaskCount() {
        return repository.queryPendingNotifyTaskCount();
    }

    private Map<String, Integer> execNotifyJob(List<NotifyTaskEntity> notifyTaskEntityList) throws Exception {
        int successCount = 0;
        int errorCount = 0;
        int retryCount = 0;
        for (NotifyTaskEntity notifyTask : notifyTaskEntityList) {
            String response = port.dispatchNotifyTask(notifyTask);
            if (NotifyTaskHTTPEnumVO.SUCCESS.getCode().equals(response)) {
                int updateCount = repository.updateNotifyTaskStatusSuccess(notifyTask);
                if (1 == updateCount) {
                    successCount += 1;
                }
            } else if (NotifyTaskHTTPEnumVO.ERROR.getCode().equals(response)) {
                if (notifyTask.getNotifyCount() > 4) {
                    int updateCount = repository.updateNotifyTaskStatusError(notifyTask);
                    if (1 == updateCount) {
                        errorCount += 1;
                    }
                } else {
                    int updateCount = repository.updateNotifyTaskStatusRetry(notifyTask);
                    if (1 == updateCount) {
                        retryCount += 1;
                    }
                }
            }
        }

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put("waitCount", notifyTaskEntityList.size());
        resultMap.put("successCount", successCount);
        resultMap.put("errorCount", errorCount);
        resultMap.put("retryCount", retryCount);

        return resultMap;
    }

    private boolean isRetryableStatus(Integer notifyStatus) {
        return null != notifyStatus && (2 == notifyStatus || 3 == notifyStatus);
    }

}

