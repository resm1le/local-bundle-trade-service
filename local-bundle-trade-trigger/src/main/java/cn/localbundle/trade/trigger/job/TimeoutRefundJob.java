package cn.localbundle.trade.trigger.job;

import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.service.ITradeRefundOrderService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 定时扫描超时未支付订单并触发退款回退。
 */
@Slf4j
@Service
public class TimeoutRefundJob {

    @Resource
    private ITradeRefundOrderService tradeRefundOrderService;

    @Resource
    private RedissonClient redissonClient;

    @Scheduled(cron = "0 */1 * * * ?")
    public void exec() {
        RLock lock = redissonClient.getLock("local_bundle_trade_timeout_refund_job_exec");
        try {
            boolean isLocked = lock.tryLock(3, 60, TimeUnit.SECONDS);
            if (!isLocked) {
                log.info("定时退款任务未获取到执行锁，跳过本轮扫描");
                return;
            }

            log.info("定时退款任务开始扫描超时未支付订单");
            List<UserTeamOrderDetailEntity> timeoutOrderList = tradeRefundOrderService.queryTimeoutUnpaidOrderList();
            if (timeoutOrderList == null || timeoutOrderList.isEmpty()) {
                log.info("定时退款任务未发现超时未支付订单");
                return;
            }

            log.info("定时退款任务扫描到超时未支付订单数量:{}", timeoutOrderList.size());

            int successCount = 0;
            int failCount = 0;
            for (UserTeamOrderDetailEntity orderDetail : timeoutOrderList) {
                try {
                    TradeRefundCommandEntity refundCommand = TradeRefundCommandEntity.builder()
                            .userId(orderDetail.getUserId())
                            .outTradeNo(orderDetail.getOutTradeNo())
                            .source(orderDetail.getSource())
                            .channel(orderDetail.getChannel())
                            .build();

                    tradeRefundOrderService.refundOrder(refundCommand);
                    successCount++;

                    log.info("定时退款成功 userId:{} outTradeNo:{}",
                            orderDetail.getUserId(), orderDetail.getOutTradeNo());
                } catch (Exception e) {
                    failCount++;
                    log.error("定时退款失败 userId:{} outTradeNo:{}",
                            orderDetail.getUserId(), orderDetail.getOutTradeNo(), e);
                }
            }

            log.info("定时退款任务执行完成 successCount:{} failCount:{}", successCount, failCount);
        } catch (Exception e) {
            log.error("定时退款任务执行异常", e);
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

}
