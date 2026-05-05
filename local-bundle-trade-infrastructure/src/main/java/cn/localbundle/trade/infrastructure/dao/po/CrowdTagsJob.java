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
public class CrowdTagsJob {

    /** 主键 ID。 */
    private Long id;
    /** 标签 ID。 */
    private String tagId;
    /** 批次 ID。 */
    private String batchId;
    /** 标签类型。 */
    private Integer tagType;
    /** 标签规则。 */
    private String tagRule;
    /** 统计开始时间。 */
    private Date statStartTime;
    /** 统计结束时间。 */
    private Date statEndTime;
    /** 任务状态。 */
    private Integer status;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
}
