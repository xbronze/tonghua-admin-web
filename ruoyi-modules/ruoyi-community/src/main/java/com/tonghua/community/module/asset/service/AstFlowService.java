package com.tonghua.community.module.asset.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstFlowReq;
import com.tonghua.community.module.asset.api.dto.AstFlowVO;

/**
 * 权益流水服务。
 *
 * @author tonghua
 */
public interface AstFlowService {

    /**
     * 分页查询权益流水。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AstFlowVO> page(AstFlowReq req, PageQuery pageQuery);

    /**
     * 查询权益流水详情。
     *
     * @param id 主键
     * @return 详情
     */
    AstFlowVO getDetail(Long id);

}
