package cn.localbundle.trade.domain.activity.service;

import cn.localbundle.trade.domain.activity.adapter.repository.IActivityRepository;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.activity.model.valobj.TeamStatisticVO;
import cn.localbundle.trade.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import cn.localbundle.trade.domain.activity.service.trial.router.ActivityStrategyHandler;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class PackageQuoteDomainService implements IPackageQuoteDomainService {

    @Resource
    private DefaultActivityStrategyFactory defaultActivityStrategyFactory;

    @Resource
    private IActivityRepository repository;

    @Override
    public PackageQuoteEntity previewQuote(PackageQuoteRequestEntity marketProductEntity) throws Exception {
        ActivityStrategyHandler<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> strategyHandler =
                defaultActivityStrategyFactory.strategyHandler();
        return strategyHandler.apply(marketProductEntity, new DefaultActivityStrategyFactory.DynamicContext());
    }

    @Override
    public List<UserTeamOrderDetailEntity> queryInProgressTeamOrderDetailList(Long activityId, String userId, Integer ownerCount, Integer randomCount) {
        List<UserTeamOrderDetailEntity> unionAllList = new ArrayList<>();

        if (ownerCount != 0) {
            List<UserTeamOrderDetailEntity> ownerList = repository.queryInProgressUserTeamOrderDetailListByOwner(activityId, userId, ownerCount);
            if (ownerList != null && !ownerList.isEmpty()) {
                unionAllList.addAll(ownerList);
            }
        }

        if (randomCount != 0) {
            List<UserTeamOrderDetailEntity> randomList = repository.queryInProgressUserTeamOrderDetailListByRandom(activityId, userId, randomCount);
            if (randomList != null && !randomList.isEmpty()) {
                unionAllList.addAll(randomList);
            }
        }

        return unionAllList;
    }

    @Override
    public TeamStatisticVO queryTeamStatisticByActivityId(Long activityId) {
        return repository.queryTeamStatisticByActivityId(activityId);
    }

}

