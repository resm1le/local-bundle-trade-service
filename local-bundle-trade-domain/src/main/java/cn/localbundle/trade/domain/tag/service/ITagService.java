package cn.localbundle.trade.domain.tag.service;

public interface ITagService {

    /**
     * 执行人群标签批次任务。
     *
     * @param tagId 标签 ID
     * @param batchId 批次 ID
     */
    void execTagBatchJob(String tagId, String batchId);
}
