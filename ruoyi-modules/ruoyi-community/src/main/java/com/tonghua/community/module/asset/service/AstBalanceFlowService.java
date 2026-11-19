package com.tonghua.community.module.asset.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowReq;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowVO;

/**
 * 余额流水服务。
 *
 * @author tonghua
 */
public interface AstBalanceFlowService {

    /**
     * 分页查询余额流水。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AstBalanceFlowVO> page(AstBalanceFlowReq req, PageQuery pageQuery);

    /**
     * 查询余额流水详情。
     *
     * @param id 主键
     * @return 详情
     */
    AstBalanceFlowVO getDetail(Long id);

}
