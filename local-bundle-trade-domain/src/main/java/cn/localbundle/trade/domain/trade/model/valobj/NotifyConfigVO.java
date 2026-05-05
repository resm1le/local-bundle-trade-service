package cn.localbundle.trade.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyConfigVO {

    /** 通知方式，支持 MQ 和 HTTP。 */
    private NotifyTypeEnumVO notifyType;
    /** MQ 通知目标。 */
    private String notifyMQ;
    /** HTTP 回调地址。 */
    private String notifyUrl;
}
