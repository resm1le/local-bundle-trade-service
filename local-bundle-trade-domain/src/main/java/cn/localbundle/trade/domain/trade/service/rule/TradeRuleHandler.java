package cn.localbundle.trade.domain.trade.service.rule;

public interface TradeRuleHandler<C, X, R> {

    R apply(C command, X context) throws Exception;

    void setNext(TradeRuleHandler<C, X, R> next);

}

