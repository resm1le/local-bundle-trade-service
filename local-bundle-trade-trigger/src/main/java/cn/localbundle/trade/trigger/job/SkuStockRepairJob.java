package cn.localbundle.trade.trigger.job;

import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import cn.localbundle.trade.trigger.metrics.TradeMetricsService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SkuStockRepairJob {

    @Resource
    private ISkuStockService skuStockService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private TradeMetricsService tradeMetricsService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void exec() {
        RLock lock = redissonClient.getLock("local_bundle_trade_sku_repair_job_exec");
        boolean locked = false;
        try {
            locked = lock.tryLock(1, 30, TimeUnit.SECONDS);
            if (!locked) {
                return;
            }

            int repaired = skuStockService.repairSkuStockReservations(50);
            int reconciled = skuStockService.reconcileSkuStock();
            if (repaired > 0) {
                tradeMetricsService.incrementSkuRepair(repaired);
            }
            if (reconciled > 0) {
                tradeMetricsService.incrementSkuReconcile(reconciled);
            }
        } catch (Exception e) {
            log.error("sku repair job failed", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
