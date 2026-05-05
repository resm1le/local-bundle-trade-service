package cn.localbundle.trade.trigger.http;

import cn.localbundle.trade.api.IDealTaskService;
import cn.localbundle.trade.api.dto.QueryNotifyTaskRequestDTO;
import cn.localbundle.trade.api.dto.QueryNotifyTaskResponseDTO;
import cn.localbundle.trade.api.dto.RetryNotifyTaskRequestDTO;
import cn.localbundle.trade.api.dto.RetryNotifyTaskResponseDTO;
import cn.localbundle.trade.api.response.Response;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.service.ITradeTaskService;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping(DealTaskController.DEAL_PREFIX)
public class DealTaskController implements IDealTaskService {

    public static final String DEAL_PREFIX = "/api/v1/deal/task/";

    @Resource
    private ITradeTaskService tradeTaskService;

    @GetMapping("query_notify_task_list")
    @Override
    public Response<List<QueryNotifyTaskResponseDTO>> queryNotifyTaskList(QueryNotifyTaskRequestDTO requestDTO) {
        validateNotifyStatus(requestDTO.getNotifyStatus());
        List<QueryNotifyTaskResponseDTO> data = tradeTaskService.queryNotifyTaskList(
                        requestDTO.getTeamId(),
                        requestDTO.getNotifyStatus(),
                        requestDTO.getNotifyCategory())
                .stream()
                .map(this::toQueryResponse)
                .collect(Collectors.toList());
        return Response.<List<QueryNotifyTaskResponseDTO>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .info(ResponseCode.SUCCESS.getInfo())
                .data(data)
                .build();
    }

    @PostMapping("retry_notify_task")
    @Override
    public Response<RetryNotifyTaskResponseDTO> retryNotifyTask(@RequestBody RetryNotifyTaskRequestDTO requestDTO) {
        if (null == requestDTO || (StringUtils.isBlank(requestDTO.getUuid()) && StringUtils.isBlank(requestDTO.getTeamId()))) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "uuid or teamId must not be blank");
        }
        try {
            Map<String, Integer> result = tradeTaskService.retryNotifyTask(requestDTO.getUuid(), requestDTO.getTeamId());
            return Response.<RetryNotifyTaskResponseDTO>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(RetryNotifyTaskResponseDTO.builder()
                            .waitCount(result.get("waitCount"))
                            .successCount(result.get("successCount"))
                            .errorCount(result.get("errorCount"))
                            .retryCount(result.get("retryCount"))
                            .build())
                    .build();
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("retry notify task error", e);
            throw new AppException(ResponseCode.UN_ERROR.getCode(), e.getMessage());
        }
    }

    private void validateNotifyStatus(Integer notifyStatus) {
        if (null == notifyStatus) {
            return;
        }
        if (!Arrays.asList(0, 1, 2, 3).contains(notifyStatus)) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "notifyStatus must be one of 0,1,2,3");
        }
    }

    private QueryNotifyTaskResponseDTO toQueryResponse(NotifyTaskEntity notifyTaskEntity) {
        return QueryNotifyTaskResponseDTO.builder()
                .activityId(notifyTaskEntity.getActivityId())
                .teamId(notifyTaskEntity.getTeamId())
                .notifyCategory(notifyTaskEntity.getNotifyCategory())
                .notifyType(notifyTaskEntity.getNotifyType())
                .notifyMQ(notifyTaskEntity.getNotifyMQ())
                .notifyUrl(notifyTaskEntity.getNotifyUrl())
                .notifyCount(notifyTaskEntity.getNotifyCount())
                .notifyStatus(notifyTaskEntity.getNotifyStatus())
                .parameterJson(notifyTaskEntity.getParameterJson())
                .uuid(notifyTaskEntity.getUuid())
                .createTime(notifyTaskEntity.getCreateTime())
                .updateTime(notifyTaskEntity.getUpdateTime())
                .build();
    }

}


