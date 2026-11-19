package com.tonghua.community.module.asset.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstFreezeReq;
import com.tonghua.community.module.asset.api.dto.AstFreezeVO;

/**
 * 权益冻结单服务。
 *
 * @author tonghua
 */
public interface AstFreezeService {

    /**
     * 分页查询权益冻结单。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AstFreezeVO> page(AstFreezeReq req, PageQuery pageQuery);

    /**
     * 查询权益冻结单详情。
     *
     * @param id 主键
     * @return 详情
     */
    AstFreezeVO getDetail(Long id);

}
