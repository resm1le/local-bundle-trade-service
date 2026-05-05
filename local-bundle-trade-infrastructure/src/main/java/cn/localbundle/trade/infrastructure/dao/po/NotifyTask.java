package cn.localbundle.trade.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyTask {

    /** 主键 ID。 */
    private Long id;
    /** 活动 ID。 */
    private Long activityId;
    /** 团队 ID。 */
    private String teamId;
    /** 通知分类。 */
    private String notifyCategory;
    /** 通知类型。 */
    private String notifyType;
    /** MQ 通知目标。 */
    private String notifyMQ;
    /** HTTP 通知地址。 */
    private String notifyUrl;
    /** 通知次数。 */
    private Integer notifyCount;
    /** 通知状态。 */
    private Integer notifyStatus;
    /** 请求参数 JSON。 */
    private String parameterJson;
    /** 唯一标识。 */
    private String uuid;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
}
