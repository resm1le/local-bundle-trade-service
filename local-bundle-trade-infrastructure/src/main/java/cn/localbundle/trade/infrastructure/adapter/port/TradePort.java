package cn.localbundle.trade.infrastructure.adapter.port;

import cn.localbundle.trade.domain.trade.adapter.port.ITradePort;
import cn.localbundle.trade.domain.trade.model.entity.NotifyTaskEntity;
import cn.localbundle.trade.domain.trade.model.valobj.NotifyTypeEnumVO;
import cn.localbundle.trade.infrastructure.event.EventPublisher;
import cn.localbundle.trade.infrastructure.gateway.TeamOrderNotifyGateway;
import cn.localbundle.trade.infrastructure.redis.IRedisService;
import cn.localbundle.trade.types.enums.NotifyTaskHTTPEnumVO;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Service
public class TradePort implements ITradePort {

    @Resource
    private TeamOrderNotifyGateway teamOrderNotifyGateway;
    @Resource
    private IRedisService redisService;
    @Resource
    private EventPublisher publisher;

    @Override
    public String dispatchNotifyTask(NotifyTaskEntity notifyTask) throws Exception {
        RLock lock = redisService.getLock(notifyTask.lockKey());
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 0, TimeUnit.SECONDS);
            if (!locked) {
                return NotifyTaskHTTPEnumVO.NULL.getCode();
            }

            if (NotifyTypeEnumVO.HTTP.getCode().equals(notifyTask.getNotifyType())) {
                if (StringUtils.isBlank(notifyTask.getNotifyUrl()) || "NULL".equalsIgnoreCase(notifyTask.getNotifyUrl())) {
                    return NotifyTaskHTTPEnumVO.SUCCESS.getCode();
                }
                return teamOrderNotifyGateway.sendNotifyCallback(notifyTask.getNotifyUrl(), notifyTask.getParameterJson());
            }

            if (NotifyTypeEnumVO.MQ.getCode().equals(notifyTask.getNotifyType())) {
                publisher.publish(notifyTask.getNotifyMQ(), notifyTask.getParameterJson());
                return NotifyTaskHTTPEnumVO.SUCCESS.getCode();
            }

            return NotifyTaskHTTPEnumVO.NULL.getCode();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return NotifyTaskHTTPEnumVO.ERROR.getCode();
        } catch (Exception e) {
            return NotifyTaskHTTPEnumVO.ERROR.getCode();
        } finally {
            if (locked && lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
