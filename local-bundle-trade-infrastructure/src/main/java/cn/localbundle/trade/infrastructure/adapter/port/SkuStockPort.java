package cn.localbundle.trade.infrastructure.adapter.port;

import cn.localbundle.trade.domain.trade.adapter.port.ISkuStockPort;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockDelayMessage;
import cn.localbundle.trade.domain.trade.service.stock.SkuStockSupport;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RBucket;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class SkuStockPort implements ISkuStockPort {

    private static final String RESERVED = "RESERVED";
    private static final String CONFIRMED = "CONFIRMED";
    private static final String RELEASED = "RELEASED";

    private static final String RESERVE_SCRIPT =
            "local available = redis.call('GET', KEYS[1]) " +
                    "if not available then return -2 end " +
                    "if redis.call('EXISTS', KEYS[2]) == 1 then " +
                    "  local state = redis.call('HGET', KEYS[2], 'status') " +
                    "  if state == '" + RESERVED + "' or state == '" + CONFIRMED + "' or state == '" + RELEASED + "' then return 0 end " +
                    "end " +
                    "if tonumber(available) < tonumber(ARGV[1]) then return -1 end " +
                    "redis.call('DECRBY', KEYS[1], ARGV[1]) " +
                    "redis.call('HMSET', KEYS[2], 'status', '" + RESERVED + "', 'quantity', ARGV[1], 'expireTime', ARGV[2]) " +
                    "redis.call('PEXPIRE', KEYS[2], ARGV[3]) " +
                    "return 1";

    private static final String CONFIRM_SCRIPT =
            "if redis.call('EXISTS', KEYS[1]) == 0 then return -2 end " +
                    "local state = redis.call('HGET', KEYS[1], 'status') " +
                    "if state == '" + CONFIRMED + "' then return 0 end " +
                    "if state ~= '" + RESERVED + "' then return -1 end " +
                    "redis.call('HSET', KEYS[1], 'status', '" + CONFIRMED + "') " +
                    "redis.call('PEXPIRE', KEYS[1], ARGV[1]) " +
                    "return 1";

    private static final String RELEASE_SCRIPT =
            "if redis.call('EXISTS', KEYS[2]) == 0 then return -2 end " +
                    "local state = redis.call('HGET', KEYS[2], 'status') " +
                    "if state == '" + RELEASED + "' then return 0 end " +
                    "if state ~= '" + RESERVED + "' then return -1 end " +
                    "redis.call('INCRBY', KEYS[1], ARGV[1]) " +
                    "redis.call('HSET', KEYS[2], 'status', '" + RELEASED + "') " +
                    "redis.call('PEXPIRE', KEYS[2], ARGV[2]) " +
                    "return 1";

    private static final String REFUND_RESTOCK_SCRIPT =
            "if redis.call('EXISTS', KEYS[2]) == 0 then return -2 end " +
                    "local state = redis.call('HGET', KEYS[2], 'status') " +
                    "if state == '" + RELEASED + "' then return 0 end " +
                    "if state ~= '" + CONFIRMED + "' then return -1 end " +
                    "redis.call('INCRBY', KEYS[1], ARGV[1]) " +
                    "redis.call('HSET', KEYS[2], 'status', '" + RELEASED + "') " +
                    "redis.call('PEXPIRE', KEYS[2], ARGV[2]) " +
                    "return 1";

    @Resource
    private RedissonClient redissonClient;

    @Override
    public boolean initAvailableStockIfAbsent(String stockKey, long availableStock) {
        RBucket<String> bucket = redissonClient.getBucket(stockKey, StringCodec.INSTANCE);
        return bucket.trySet(String.valueOf(availableStock));
    }

    @Override
    public SkuStockPortResult reserve(String stockKey, String reservationKey, int quantity, long expireTimeMillis, long ttlMillis) {
        Long result = evalLong(
                RESERVE_SCRIPT,
                Arrays.asList(stockKey, reservationKey),
                quantity,
                expireTimeMillis,
                ttlMillis
        );
        if (null == result) {
            return SkuStockPortResult.INVALID_STATE;
        }
        switch (result.intValue()) {
            case 1:
                return SkuStockPortResult.SUCCESS;
            case 0:
                return SkuStockPortResult.ALREADY_PROCESSED;
            case -1:
                return SkuStockPortResult.OUT_OF_STOCK;
            case -2:
                return SkuStockPortResult.NOT_FOUND;
            default:
                return SkuStockPortResult.INVALID_STATE;
        }
    }

    @Override
    public SkuStockPortResult confirm(String reservationKey, long ttlMillis) {
        return convertDefault(evalLong(CONFIRM_SCRIPT, Arrays.asList(reservationKey), ttlMillis));
    }

    @Override
    public SkuStockPortResult release(String stockKey, String reservationKey, int quantity, long ttlMillis) {
        return convertDefault(evalLong(RELEASE_SCRIPT, Arrays.asList(stockKey, reservationKey), quantity, ttlMillis));
    }

    @Override
    public SkuStockPortResult refundRestock(String stockKey, String reservationKey, int quantity, long ttlMillis) {
        return convertDefault(evalLong(REFUND_RESTOCK_SCRIPT, Arrays.asList(stockKey, reservationKey), quantity, ttlMillis));
    }

    @Override
    public Long getAvailableStock(String stockKey) {
        String value = redissonClient.<String>getBucket(stockKey, StringCodec.INSTANCE).get();
        return null == value ? null : Long.parseLong(value);
    }

    @Override
    public void setAvailableStock(String stockKey, long availableStock) {
        redissonClient.<String>getBucket(stockKey, StringCodec.INSTANCE).set(String.valueOf(availableStock));
    }

    @Override
    public void offerDelayedRelease(SkuStockDelayMessage delayMessage, long delay, TimeUnit timeUnit) {
        RBlockingQueue<SkuStockDelayMessage> blockingQueue = redissonClient.getBlockingQueue(SkuStockSupport.delayedQueueKey());
        RDelayedQueue<SkuStockDelayMessage> delayedQueue = redissonClient.getDelayedQueue(blockingQueue);
        delayedQueue.offer(delayMessage, delay, timeUnit);
    }

    @Override
    public List<SkuStockDelayMessage> pollDelayedReleaseMessages(int maxCount) {
        RBlockingQueue<SkuStockDelayMessage> blockingQueue = redissonClient.getBlockingQueue(SkuStockSupport.delayedQueueKey());
        List<SkuStockDelayMessage> messages = new ArrayList<>();
        for (int i = 0; i < maxCount; i++) {
            SkuStockDelayMessage message = blockingQueue.poll();
            if (null == message) {
                break;
            }
            messages.add(message);
        }
        return messages;
    }

    private Long evalLong(String script, List<Object> keys, Object... args) {
        Object value = redissonClient.getScript(StringCodec.INSTANCE)
                .eval(RScript.Mode.READ_WRITE, script, RScript.ReturnType.INTEGER, keys, args);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }

    private SkuStockPortResult convertDefault(Long result) {
        if (null == result) {
            return SkuStockPortResult.INVALID_STATE;
        }
        switch (result.intValue()) {
            case 1:
                return SkuStockPortResult.SUCCESS;
            case 0:
                return SkuStockPortResult.ALREADY_PROCESSED;
            case -2:
                return SkuStockPortResult.NOT_FOUND;
            default:
                return SkuStockPortResult.INVALID_STATE;
        }
    }
}
