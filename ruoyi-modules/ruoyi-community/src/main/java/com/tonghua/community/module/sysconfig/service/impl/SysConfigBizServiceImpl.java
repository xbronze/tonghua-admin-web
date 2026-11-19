package com.tonghua.community.module.sysconfig.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.sysconfig.entity.ConfigParam;
import com.tonghua.community.module.sysconfig.entity.JobFailLog;
import com.tonghua.community.module.sysconfig.mapper.ConfigParamMapper;
import com.tonghua.community.module.sysconfig.mapper.JobFailLogMapper;
import com.tonghua.community.module.sysconfig.service.SysConfigBizService;

import java.time.LocalDateTime;

/**
 * 业务参数与任务日志服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class SysConfigBizServiceImpl implements SysConfigBizService {

    private final ConfigParamMapper configParamMapper;
    private final JobFailLogMapper jobFailLogMapper;

    @Override
    public String getValue(String key) {
        ConfigParam param = configParamMapper.selectOne(Wrappers.<ConfigParam>lambdaQuery()
            .eq(ConfigParam::getParamKey, key)
            .last("limit 1"));
        if (param == null || StringUtils.isBlank(param.getParamValue())) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return param.getParamValue();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markJobFixed(Long id) {
        JobFailLog log = jobFailLogMapper.selectById(id);
        if (log == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        jobFailLogMapper.update(null, Wrappers.<JobFailLog>lambdaUpdate()
            .set(JobFailLog::getStatus, "FIXED")
            .set(JobFailLog::getFixedAt, LocalDateTime.now())
            .eq(JobFailLog::getId, id));
    }

}
