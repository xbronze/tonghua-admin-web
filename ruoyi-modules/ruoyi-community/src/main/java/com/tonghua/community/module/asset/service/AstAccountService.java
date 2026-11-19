package com.tonghua.community.module.asset.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstAccountReq;
import com.tonghua.community.module.asset.api.dto.AstAccountVO;

/**
 * 权益账户服务。
 *
 * @author tonghua
 */
public interface AstAccountService {

    /**
     * 分页查询权益账户。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AstAccountVO> page(AstAccountReq req, PageQuery pageQuery);

    /**
     * 查询权益账户详情。
     *
     * @param id 主键
     * @return 详情
     */
    AstAccountVO getDetail(Long id);

}
