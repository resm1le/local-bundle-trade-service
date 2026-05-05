package cn.localbundle.trade.domain.trade.service.rule;

public class TradeRuleChain<C, X, R> {

    private final TradeRuleHandler<C, X, R> head;

    public TradeRuleChain(TradeRuleHandler<C, X, R> head) {
        this.head = head;
    }

    public R apply(C command, X context) throws Exception {
        if (null == head) {
            throw new IllegalStateException("trade rule chain head is missing");
        }
        return head.apply(command, context);
    }

}

