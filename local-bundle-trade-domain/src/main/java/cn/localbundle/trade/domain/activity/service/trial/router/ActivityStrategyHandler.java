package cn.localbundle.trade.domain.activity.service.trial.router;

public interface ActivityStrategyHandler<P, C, R> {

    R apply(P requestParameter, C dynamicContext) throws Exception;

}

