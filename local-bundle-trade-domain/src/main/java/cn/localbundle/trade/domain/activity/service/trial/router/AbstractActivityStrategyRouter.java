package cn.localbundle.trade.domain.activity.service.trial.router;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

public abstract class AbstractActivityStrategyRouter<P, C, R> implements ActivityStrategyHandler<P, C, R> {

    protected final ActivityStrategyHandler<P, C, R> defaultStrategyHandler = (requestParameter, dynamicContext) -> null;

    @Override
    public R apply(P requestParameter, C dynamicContext) throws Exception {
        multiThread(requestParameter, dynamicContext);
        return doApply(requestParameter, dynamicContext);
    }

    protected void multiThread(P requestParameter, C dynamicContext) throws ExecutionException, InterruptedException, TimeoutException {
        // default no-op
    }

    protected abstract R doApply(P requestParameter, C dynamicContext) throws Exception;

    protected abstract ActivityStrategyHandler<P, C, R> get(P requestParameter, C dynamicContext) throws Exception;

    protected R router(P requestParameter, C dynamicContext) throws Exception {
        ActivityStrategyHandler<P, C, R> nextHandler = get(requestParameter, dynamicContext);
        if (null == nextHandler || defaultStrategyHandler == nextHandler) {
            return null;
        }
        return nextHandler.apply(requestParameter, dynamicContext);
    }

}

