package com.tonghua.community.module.sysconfig.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.sysconfig.api.dto.JobFailLogReq;
import com.tonghua.community.module.sysconfig.api.dto.JobFailLogVO;

/**
 * 任务失败明细服务。
 *
 * @author tonghua
 */
public interface JobFailLogService {

    /**
     * 分页查询任务失败明细。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<JobFailLogVO> page(JobFailLogReq req, PageQuery pageQuery);

    /**
     * 查询任务失败明细详情。
     *
     * @param id 主键
     * @return 详情
     */
    JobFailLogVO getDetail(Long id);

}
