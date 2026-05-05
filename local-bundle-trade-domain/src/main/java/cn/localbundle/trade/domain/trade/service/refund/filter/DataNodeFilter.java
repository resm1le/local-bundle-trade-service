package cn.localbundle.trade.domain.trade.service.refund.filter;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.service.refund.factory.TradeRefundRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 退款前的数据加载节点。
 */
@Slf4j
@Service
public class DataNodeFilter extends AbstractTradeRuleHandler<TradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext, TradeRefundBehaviorEntity> {

    @Resource
    private ITradeRepository repository;

    @Override
    public TradeRefundBehaviorEntity apply(TradeRefundCommandEntity tradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("退款过滤-加载订单与团队数据 userId:{} outTradeNo:{}",
                tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());

        TradeOrderEntity tradeOrderEntity = repository.queryTradeOrderByOutTradeNo(
                tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());
        String teamId = tradeOrderEntity.getTeamId();
        TeamOrderEntity teamOrderEntity = repository.queryTeamOrderByTeamId(teamId);

        dynamicContext.setTradeOrderEntity(tradeOrderEntity);
        dynamicContext.setTeamOrderEntity(teamOrderEntity);

        return next(tradeRefundCommandEntity, dynamicContext);
    }
}
