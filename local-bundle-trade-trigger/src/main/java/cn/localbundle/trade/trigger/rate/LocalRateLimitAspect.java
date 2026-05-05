package cn.localbundle.trade.trigger.rate;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
public class LocalRateLimitAspect {

    private static final String RATE_LIMIT_KEY_PREFIX = "local_bundle_trade_rate_limit";
    private static final String BLACKLIST_KEY_PREFIX = "local_bundle_trade_rate_limit_blacklist";
    private static final long BLACKLIST_SECONDS = 600L;

    @Resource
    private RedissonClient redissonClient;

    @Around("@annotation(localRateLimit)")
    public Object doAround(ProceedingJoinPoint joinPoint, LocalRateLimit localRateLimit) throws Throwable {
        String keyValue = extractKeyValue(joinPoint.getArgs(), localRateLimit.key());
        if (StringUtils.isBlank(keyValue)) {
            return joinPoint.proceed();
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodKey = joinPoint.getTarget().getClass().getSimpleName() + ":" + signature.getMethod().getName();
        if (!tryAcquire(methodKey, keyValue, localRateLimit.permitsPerSecond(), localRateLimit.blacklistCount())) {
            return invokeFallback(joinPoint, localRateLimit.fallbackMethod());
        }

        return joinPoint.proceed();
    }

    private boolean tryAcquire(String methodKey, String keyValue, double permitsPerSecond, int blacklistCount) {
        String blacklistKey = BLACKLIST_KEY_PREFIX + ":" + methodKey + ":" + keyValue;
        RBucket<String> blacklistBucket = redissonClient.getBucket(blacklistKey);
        if (blacklistBucket.isExists()) {
            return false;
        }

        long currentSecond = System.currentTimeMillis() / 1000;
        String counterKey = RATE_LIMIT_KEY_PREFIX + ":" + methodKey + ":" + keyValue + ":" + currentSecond;
        RAtomicLong counter = redissonClient.getAtomicLong(counterKey);
        long counterValue = counter.incrementAndGet();
        if (1 == counterValue) {
            counter.expire(Duration.ofSeconds(2));
        }

        if (counterValue <= Math.max(1L, (long) Math.ceil(permitsPerSecond))) {
            return true;
        }

        String violationKey = blacklistKey + ":count";
        RAtomicLong violationCounter = redissonClient.getAtomicLong(violationKey);
        long violations = violationCounter.incrementAndGet();
        if (1 == violations) {
            violationCounter.expire(BLACKLIST_SECONDS, TimeUnit.SECONDS);
        }

        if (violations >= Math.max(1, blacklistCount)) {
            blacklistBucket.set("1", BLACKLIST_SECONDS, TimeUnit.SECONDS);
        }

        log.warn("local rate limit blocked method:{} key:{} count:{} violations:{}", methodKey, keyValue, counterValue, violations);
        return false;
    }

    private Object invokeFallback(ProceedingJoinPoint joinPoint, String fallbackMethodName) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method fallbackMethod = joinPoint.getTarget().getClass().getMethod(fallbackMethodName, signature.getMethod().getParameterTypes());
        return fallbackMethod.invoke(joinPoint.getTarget(), joinPoint.getArgs());
    }

    private String extractKeyValue(Object[] args, String key) {
        if (null == args) {
            return null;
        }

        for (Object arg : args) {
            if (null == arg) {
                continue;
            }

            if (arg instanceof String && StringUtils.equals("value", key)) {
                return (String) arg;
            }

            BeanWrapperImpl beanWrapper = new BeanWrapperImpl(arg);
            if (beanWrapper.isReadableProperty(key)) {
                Object propertyValue = beanWrapper.getPropertyValue(key);
                return null == propertyValue ? null : String.valueOf(propertyValue);
            }
        }

        return null;
    }

}

