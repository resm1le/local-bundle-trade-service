package cn.localbundle.trade.infrastructure.adapter.repository;

import cn.localbundle.trade.infrastructure.dcc.DCCService;
import cn.localbundle.trade.infrastructure.redis.IRedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.function.Supplier;

public abstract class AbstractRepository {

    private static final Logger logger = LoggerFactory.getLogger(AbstractRepository.class);

    @Resource
    protected IRedisService redisService;

    @Resource
    protected DCCService dccService;

    protected <T> T getFromCacheOrDb(String cacheKey, Supplier<T> dbFallback) {
        if (dccService.isCacheOpenSwitch()) {
            T cacheResult = redisService.getValue(cacheKey);
            if (null != cacheResult) {
                return cacheResult;
            }

            T dbResult = dbFallback.get();
            if (null == dbResult) {
                return null;
            }

            redisService.setValue(cacheKey, dbResult);
            return dbResult;
        }

        logger.warn("cache switch is off, fallback to db. key={}", cacheKey);
        return dbFallback.get();
    }

    protected <T> T getFromCacheOrDb(String cacheKey, Supplier<T> dbFallback, long expired) {
        if (dccService.isCacheOpenSwitch()) {
            T cacheResult = redisService.getValue(cacheKey);
            if (null != cacheResult) {
                return cacheResult;
            }

            T dbResult = dbFallback.get();
            if (null == dbResult) {
                return null;
            }

            redisService.setValue(cacheKey, dbResult, expired);
            return dbResult;
        }

        logger.warn("cache switch is off, fallback to db. key={}", cacheKey);
        return dbFallback.get();
    }
}
