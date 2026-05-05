package cn.localbundle.trade.infrastructure.redis;

import org.redisson.api.RBitSet;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RCountDownLatch;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RPermitExpirableSemaphore;
import org.redisson.api.RQueue;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RSemaphore;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

public interface IRedisService {

    <T> void setValue(String key, T value);

    <T> void setValue(String key, T value, long expired);

    <T> T getValue(String key);

    <T> RQueue<T> getQueue(String key);

    <T> RBlockingQueue<T> getBlockingQueue(String key);

    <T> RDelayedQueue<T> getDelayedQueue(RBlockingQueue<T> rBlockingQueue);

    void setAtomicLong(String key, long value);

    Long getAtomicLong(String key);

    long incr(String key);

    long incrBy(String key, long delta);

    long decr(String key);

    long decrBy(String key, long delta);

    void remove(String key);

    boolean isExists(String key);

    void addToSet(String key, String value);

    boolean isSetMember(String key, String value);

    void addToList(String key, String value);

    String getFromList(String key, int index);

    <K, V> RMap<K, V> getMap(String key);

    void addToMap(String key, String field, String value);

    String getFromMap(String key, String field);

    <K, V> V getFromMap(String key, K field);

    void addToSortedSet(String key, String value);

    RLock getLock(String key);

    RLock getFairLock(String key);

    RReadWriteLock getReadWriteLock(String key);

    RSemaphore getSemaphore(String key);

    RPermitExpirableSemaphore getPermitExpirableSemaphore(String key);

    RCountDownLatch getCountDownLatch(String key);

    <T> RBloomFilter<T> getBloomFilter(String key);

    Boolean setNx(String key);

    Boolean setNx(String key, long expired, TimeUnit timeUnit);

    RBitSet getBitSet(String key);

    default int getIndexFromUserId(String userId) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(userId.getBytes(StandardCharsets.UTF_8));
            BigInteger bigInt = new BigInteger(1, hashBytes);
            return bigInt.mod(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }
}
