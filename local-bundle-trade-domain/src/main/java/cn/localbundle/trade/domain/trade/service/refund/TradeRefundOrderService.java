package cn.localbundle.trade.domain.trade.service.refund;

import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.model.valobj.RefundTypeEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.TeamRefundSuccess;
import cn.localbundle.trade.domain.trade.service.ITradeRefundOrderService;
import cn.localbundle.trade.domain.trade.service.refund.business.IRefundOrderStrategy;
import cn.localbundle.trade.domain.trade.service.refund.factory.TradeRefundRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TradeRefundOrderService implements ITradeRefundOrderService {

    @Resource
    private TradeRuleChain<TradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext, TradeRefundBehaviorEntity> tradeRefundRuleFilter;

    private final ITradeRepository repository;
    private final Map<String, IRefundOrderStrategy> refundOrderStrategyMap;

    public TradeRefundOrderService(ITradeRepository repository, Map<String, IRefundOrderStrategy> refundOrderStrategyMap) {
        this.repository = repository;
        this.refundOrderStrategyMap = refundOrderStrategyMap;
    }

    @Override
    public TradeRefundBehaviorEntity refundOrder(TradeRefundCommandEntity tradeRefundCommandEntity) throws Exception {
        log.info("交易退款 userId:{} outTradeNo:{}",
                tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());
        return tradeRefundRuleFilter.apply(tradeRefundCommandEntity, new TradeRefundRuleFilterFactory.DynamicContext());
    }

    @Override
    public void restoreTeamLockStock(TeamRefundSuccess teamRefundSuccess) throws Exception {
        log.info("恢复组队锁单库存 userId:{} activityId:{} teamId:{}",
                teamRefundSuccess.getUserId(), teamRefundSuccess.getActivityId(), teamRefundSuccess.getTeamId());
        RefundTypeEnumVO refundTypeEnumVO = RefundTypeEnumVO.getRefundTypeEnumVOByCode(teamRefundSuccess.getType());
        IRefundOrderStrategy refundOrderStrategy = refundOrderStrategyMap.get(refundTypeEnumVO.getStrategy());
        refundOrderStrategy.reverseStock(teamRefundSuccess);
    }

    @Override
    public List<UserTeamOrderDetailEntity> queryTimeoutUnpaidOrderList() {
        log.info("查询超时未支付订单列表");
        return repository.queryTimeoutUnpaidOrderList();
    }

}
