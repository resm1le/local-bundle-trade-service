package cn.localbundle.trade.domain.trade.service.settlement.filter;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import cn.localbundle.trade.domain.trade.service.settlement.factory.TradeSettlementRuleFilterFactory;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 结算前的可结算校验。
 */
@Slf4j
@Service
public class SettableRuleFilter extends AbstractTradeRuleHandler<TradeSettlementRuleCommandEntity, TradeSettlementRuleFilterFactory.DynamicContext, TradeSettlementRuleFilterBackEntity> {

    @Resource
    private ITradeRepository repository;

    @Override
    public TradeSettlementRuleFilterBackEntity apply(TradeSettlementRuleCommandEntity requestParameter, TradeSettlementRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("settlement settable check userId:{} outTradeNo:{}",
                requestParameter.getUserId(), requestParameter.getOutTradeNo());

        TradeOrderEntity tradeOrderEntity = dynamicContext.getTradeOrderEntity();
        TeamOrderEntity teamOrderEntity = repository.queryTeamOrderByTeamId(tradeOrderEntity.getTeamId());
        Date outTradeTime = requestParameter.getOutTradeTime();

        if (!outTradeTime.before(teamOrderEntity.getValidEndTime())) {
            log.error("settlement time exceeds team validity window teamId:{} outTradeNo:{}",
                    teamOrderEntity.getTeamId(), requestParameter.getOutTradeNo());
            throw new AppException(ResponseCode.E0106);
        }

        dynamicContext.setTeamOrderEntity(teamOrderEntity);
        return next(requestParameter, dynamicContext);
    }

}


