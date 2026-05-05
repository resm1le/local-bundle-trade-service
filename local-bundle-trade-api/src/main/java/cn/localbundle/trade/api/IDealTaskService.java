package cn.localbundle.trade.api;

import cn.localbundle.trade.api.dto.QueryNotifyTaskRequestDTO;
import cn.localbundle.trade.api.dto.QueryNotifyTaskResponseDTO;
import cn.localbundle.trade.api.dto.RetryNotifyTaskRequestDTO;
import cn.localbundle.trade.api.dto.RetryNotifyTaskResponseDTO;
import cn.localbundle.trade.api.response.Response;

import java.util.List;

public interface IDealTaskService {

    Response<List<QueryNotifyTaskResponseDTO>> queryNotifyTaskList(QueryNotifyTaskRequestDTO requestDTO);

    Response<RetryNotifyTaskResponseDTO> retryNotifyTask(RetryNotifyTaskRequestDTO requestDTO);

}


