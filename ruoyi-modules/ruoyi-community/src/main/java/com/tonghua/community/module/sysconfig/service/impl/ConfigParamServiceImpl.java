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
import com.tonghua.community.module.sysconfig.api.dto.ConfigParamReq;
import com.tonghua.community.module.sysconfig.api.dto.ConfigParamVO;
import com.tonghua.community.module.sysconfig.entity.ConfigParam;
import com.tonghua.community.module.sysconfig.mapper.ConfigParamMapper;
import com.tonghua.community.module.sysconfig.service.ConfigParamService;

/**
 * 业务参数服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class ConfigParamServiceImpl implements ConfigParamService {

    private final ConfigParamMapper mapper;

    @Override
    public PageResult<ConfigParamVO> page(ConfigParamReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<ConfigParam> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(req.getParamKey()), ConfigParam::getParamKey, req.getParamKey());
        lqw.eq(StringUtils.isNotBlank(req.getGroupName()), ConfigParam::getGroupName, req.getGroupName());
        lqw.eq(StringUtils.isNotBlank(req.getValueType()), ConfigParam::getValueType, req.getValueType());
        lqw.orderByDesc(ConfigParam::getId);
        Page<ConfigParamVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public ConfigParamVO getDetail(Long id) {
        ConfigParamVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ConfigParamReq req) {
        checkParamKeyUnique(req.getParamKey(), null);
        ConfigParam entity = MapstructUtils.convert(req, ConfigParam.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ConfigParamReq req) {
        ConfigParam existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        checkParamKeyUnique(req.getParamKey(), req.getId());
        ConfigParam entity = MapstructUtils.convert(req, ConfigParam.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    /**
     * 校验参数键在有效数据内唯一（唯一键已降级为普通索引以兼容逻辑删除重建）。
     */
    private void checkParamKeyUnique(String paramKey, Long excludeId) {
        Long count = mapper.selectCount(Wrappers.<ConfigParam>lambdaQuery()
            .eq(ConfigParam::getParamKey, paramKey)
            .ne(excludeId != null, ConfigParam::getId, excludeId));
        if (count != null && count > 0) {
            throw ErrorCode.PARAM_KEY_EXISTS.exception();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ConfigParam existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        mapper.deleteById(id);
    }

}
