package cn.localbundle.trade.trigger.job;

import cn.localbundle.trade.domain.trade.service.ITradeTaskService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class TeamOrderNotifyJob {

    @Resource
    private ITradeTaskService tradeTaskService;

    @Resource
    private RedissonClient redissonClient;

    @Scheduled(cron = "0 0 0 * * ?")
    public void exec() {
        RLock lock = redissonClient.getLock("local_bundle_trade_notify_job_exec");
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 0, TimeUnit.SECONDS);
            if (!locked) {
                return;
            }

            Map<String, Integer> result = tradeTaskService.execNotifyJob();
            log.info("notify job executed, result={}", JSON.toJSONString(result));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("notify job interrupted", e);
        } catch (Exception e) {
            log.error("notify job failed", e);
        } finally {
            if (locked && lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
