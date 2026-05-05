package cn.localbundle.trade.domain.trade.model.valobj;

import lombok.*;

/**
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamProgressVO {

    /** 鐩爣鏁伴噺 */
    private Integer targetCount;
    /** 瀹屾垚鏁伴噺 */
    private Integer completeCount;
    /** 閿佸崟鏁伴噺 */
    private Integer lockCount;

}


