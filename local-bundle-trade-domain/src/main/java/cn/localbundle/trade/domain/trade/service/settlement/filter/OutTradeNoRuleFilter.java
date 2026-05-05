package cn.localbundle.trade.domain.trade.service.settlement.filter;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import cn.localbundle.trade.domain.trade.service.settlement.factory.TradeSettlementRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 */
@Slf4j
@Service
public class OutTradeNoRuleFilter extends AbstractTradeRuleHandler<TradeSettlementRuleCommandEntity, TradeSettlementRuleFilterFactory.DynamicContext, TradeSettlementRuleFilterBackEntity> {

    @Resource
    private ITradeRepository repository;

    @Override
    public TradeSettlementRuleFilterBackEntity apply(TradeSettlementRuleCommandEntity requestParameter, TradeSettlementRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("settlement outTradeNo check userId:{} outTradeNo:{}",
                requestParameter.getUserId(), requestParameter.getOutTradeNo());

        TradeOrderEntity tradeOrderEntity = repository.queryTradeOrderByOutTradeNo(
                requestParameter.getUserId(), requestParameter.getOutTradeNo());

        if (null == tradeOrderEntity || TradeOrderStatusEnumVO.CLOSE.equals(tradeOrderEntity.getTradeOrderStatusEnumVO())) {
            log.error("trade order is missing or already closed userId:{} outTradeNo:{}",
                    requestParameter.getUserId(), requestParameter.getOutTradeNo());
            throw new AppException(ResponseCode.E0104);
        }

        dynamicContext.setTradeOrderEntity(tradeOrderEntity);

        return next(requestParameter, dynamicContext);
    }

}



