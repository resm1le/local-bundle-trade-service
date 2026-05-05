package cn.localbundle.trade.api.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class RetryNotifyTaskResponseDTO implements Serializable {

    private static final long serialVersionUID = -7564102464403741136L;

    private Integer waitCount;
    private Integer successCount;
    private Integer errorCount;
    private Integer retryCount;

}

