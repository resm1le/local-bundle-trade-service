package cn.localbundle.trade.trigger.job;

import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SkuStockDelayReleaseJob {

    @Resource
    private ISkuStockService skuStockService;
    @Resource
    private RedissonClient redissonClient;

    @Scheduled(fixedDelay = 5000L)
    public void exec() {
        RLock lock = redissonClient.getLock("local_bundle_trade_sku_delay_release_job_exec");
        boolean locked = false;
        try {
            locked = lock.tryLock(1, 3, TimeUnit.SECONDS);
            if (!locked) {
                return;
            }
            int processed = skuStockService.processExpiredReleaseMessages(20);
            if (processed > 0) {
                log.info("sku delay release processed count:{}", processed);
            }
        } catch (Exception e) {
            log.error("sku delay release job failed", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
