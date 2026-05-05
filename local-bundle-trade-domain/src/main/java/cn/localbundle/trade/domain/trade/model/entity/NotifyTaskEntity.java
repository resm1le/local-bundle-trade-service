package cn.localbundle.trade.domain.trade.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyTaskEntity {

    private Long activityId;
    private String teamId;
    private String notifyCategory;
    private String notifyType;
    private String notifyMQ;
    private String notifyUrl;
    private Integer notifyCount;
    private Integer notifyStatus;
    private String parameterJson;
    private String uuid;
    private Date createTime;
    private Date updateTime;

    public String lockKey() {
        return "notify_job_lock_key_" + this.uuid;
    }

}

