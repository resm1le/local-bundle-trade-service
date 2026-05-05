package cn.localbundle.trade.infrastructure.dcc;

import cn.localbundle.trade.types.common.Constants;
import org.redisson.api.RMap;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@Service
public class DCCService {

    private static final String CONFIG_MAP_KEY = "local_bundle_trade_dynamic_config";
    private static final String CONFIG_TOPIC_KEY = "local_bundle_trade_dynamic_config_topic";

    private static final String DOWNGRADE_SWITCH_KEY = "downgradeSwitch";
    private static final String CUT_RANGE_KEY = "cutRange";
    private static final String SC_BLACKLIST_KEY = "scBlacklist";
    private static final String CACHE_SWITCH_KEY = "cacheSwitch";

    @Resource
    private RedissonClient redissonClient;

    private volatile String downgradeSwitch;
    private volatile String cutRange;
    private volatile String scBlacklist;
    private volatile String cacheOpenSwitch;

    private Integer listenerId;

    @PostConstruct
    public void init() {
        RMap<String, String> configMap = redissonClient.getMap(CONFIG_MAP_KEY);
        putDefaultValue(configMap, DOWNGRADE_SWITCH_KEY, "0");
        putDefaultValue(configMap, CUT_RANGE_KEY, "100");
        putDefaultValue(configMap, SC_BLACKLIST_KEY, "s02c02");
        putDefaultValue(configMap, CACHE_SWITCH_KEY, "0");
        refreshLocalCache(configMap);

        RTopic topic = redissonClient.getTopic(CONFIG_TOPIC_KEY);
        listenerId = topic.addListener(ConfigAttribute.class, (channel, attribute) -> {
            if (null == attribute) {
                return;
            }
            configMap.put(attribute.getKey(), attribute.getValue());
            refreshLocalCache(configMap);
        });
    }

    @PreDestroy
    public void destroy() {
        if (null != listenerId) {
            redissonClient.getTopic(CONFIG_TOPIC_KEY).removeListener(listenerId);
        }
    }

    public void updateConfig(String key, String value) {
        RMap<String, String> configMap = redissonClient.getMap(CONFIG_MAP_KEY);
        configMap.put(key, value);
        refreshLocalCache(configMap);
        redissonClient.getTopic(CONFIG_TOPIC_KEY).publish(new ConfigAttribute(key, value));
    }

    public boolean isDowngradeSwitch() {
        return "1".equals(downgradeSwitch);
    }

    public boolean isCutRange(String userId) {
        int hashCode = Math.abs(userId.hashCode());
        int lastTwoDigits = hashCode % 100;
        return lastTwoDigits <= Integer.parseInt(cutRange);
    }

    public boolean isSCBlackIntercept(String source, String channel) {
        List<String> list = Arrays.asList(scBlacklist.split(Constants.SPLIT));
        return list.contains(source + channel);
    }

    public boolean isCacheOpenSwitch() {
        return "0".equals(cacheOpenSwitch);
    }

    private void putDefaultValue(RMap<String, String> configMap, String key, String value) {
        configMap.putIfAbsent(key, value);
    }

    private void refreshLocalCache(RMap<String, String> configMap) {
        downgradeSwitch = configMap.getOrDefault(DOWNGRADE_SWITCH_KEY, "0");
        cutRange = configMap.getOrDefault(CUT_RANGE_KEY, "100");
        scBlacklist = configMap.getOrDefault(SC_BLACKLIST_KEY, "s02c02");
        cacheOpenSwitch = configMap.getOrDefault(CACHE_SWITCH_KEY, "0");
    }

}

