package cn.localbundle.trade.domain.trade.service.rule;

public final class TradeRuleChainBuilder {

    private TradeRuleChainBuilder() {
    }

    @SafeVarargs
    public static <C, X, R> TradeRuleChain<C, X, R> build(TradeRuleHandler<C, X, R>... handlers) {
        if (null == handlers || 0 == handlers.length) {
            throw new IllegalArgumentException("trade rule handlers must not be empty");
        }

        for (int i = 0; i < handlers.length - 1; i++) {
            handlers[i].setNext(handlers[i + 1]);
        }

        return new TradeRuleChain<>(handlers[0]);
    }

}

