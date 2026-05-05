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
public class CrowdTags {

    /** 主键 ID。 */
    private Long id;
    /** 标签 ID。 */
    private String tagId;
    /** 标签名称。 */
    private String tagName;
    /** 标签描述。 */
    private String tagDesc;
    /** 标签统计值。 */
    private Integer statistics;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
}
