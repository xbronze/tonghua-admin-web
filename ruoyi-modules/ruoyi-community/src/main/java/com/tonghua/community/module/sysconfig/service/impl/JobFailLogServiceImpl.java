package com.tonghua.community.module.sysconfig.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.sysconfig.api.dto.JobFailLogReq;
import com.tonghua.community.module.sysconfig.api.dto.JobFailLogVO;
import com.tonghua.community.module.sysconfig.entity.JobFailLog;
import com.tonghua.community.module.sysconfig.mapper.JobFailLogMapper;
import com.tonghua.community.module.sysconfig.service.JobFailLogService;

/**
 * 任务失败明细服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class JobFailLogServiceImpl implements JobFailLogService {

    private final JobFailLogMapper mapper;

    @Override
    public PageResult<JobFailLogVO> page(JobFailLogReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<JobFailLog> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(req.getJobName()), JobFailLog::getJobName, req.getJobName());
        lqw.eq(req.getBizId() != null, JobFailLog::getBizId, req.getBizId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), JobFailLog::getStatus, req.getStatus());
        lqw.orderByDesc(JobFailLog::getId);
        Page<JobFailLogVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public JobFailLogVO getDetail(Long id) {
        JobFailLogVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
