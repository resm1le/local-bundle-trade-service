package cn.localbundle.trade.domain.tag.service;

import cn.localbundle.trade.domain.tag.adapter.repository.ITagRepository;
import cn.localbundle.trade.domain.tag.model.entity.CrowdTagsJobEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class TagService implements ITagService {

    @Resource
    private ITagRepository repository;

    @Override
    public void execTagBatchJob(String tagId, String batchId) {
        log.info("执行标签批处理 tagId:{} batchId:{}", tagId, batchId);

        CrowdTagsJobEntity crowdTagsJobEntity = repository.queryCrowdTagsJobEntity(tagId, batchId);
        log.info("标签批处理作业加载完成 tagId:{} batchId:{} job:{}", tagId, batchId, crowdTagsJobEntity);

        List<String> userIdList = Arrays.asList(
                "demo01", "liergou", "xfg01", "xfg02", "xfg03", "xfg04",
                "xfg05", "xfg06", "xfg07", "xfg08", "xfg09");

        for (String userId : userIdList) {
            repository.addCrowdTagsUserId(tagId, userId);
        }

        repository.updateCrowdTagsStatistics(tagId, userIdList.size());
    }

}
