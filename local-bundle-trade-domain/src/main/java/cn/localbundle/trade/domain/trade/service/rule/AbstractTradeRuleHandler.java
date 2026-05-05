package cn.localbundle.trade.domain.trade.service.rule;

public abstract class AbstractTradeRuleHandler<C, X, R> implements TradeRuleHandler<C, X, R> {

    private TradeRuleHandler<C, X, R> next;

    @Override
    public void setNext(TradeRuleHandler<C, X, R> next) {
        this.next = next;
    }

    protected R next(C command, X context) throws Exception {
        if (null == next) {
            throw new IllegalStateException("trade rule chain is not completed");
        }
        return next.apply(command, context);
    }

}

