package cn.localbundle.trade.trigger.rate;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LocalRateLimit {

    String key();

    String fallbackMethod();

    double permitsPerSecond();

    int blacklistCount() default 1;

}

