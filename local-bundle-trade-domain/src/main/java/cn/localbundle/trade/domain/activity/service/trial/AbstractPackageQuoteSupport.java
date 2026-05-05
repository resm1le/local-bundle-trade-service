package cn.localbundle.trade.domain.activity.service.trial;

import cn.localbundle.trade.domain.activity.adapter.repository.IActivityRepository;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import cn.localbundle.trade.domain.activity.service.trial.router.AbstractActivityStrategyRouter;

import javax.annotation.Resource;

public abstract class AbstractPackageQuoteSupport<MP, DC, TB> extends AbstractActivityStrategyRouter<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> {

    protected long timeout = 5000;

    @Resource
    protected IActivityRepository repository;

}


