package cn.localbundle.trade.domain.tag.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CrowdTagsJobEntity {

    /** 标签类型。 */
    private Integer tagType;
    /** 标签规则。 */
    private String tagRule;
    /** 统计开始时间。 */
    private Date statStartTime;
    /** 统计结束时间。 */
    private Date statEndTime;
}
