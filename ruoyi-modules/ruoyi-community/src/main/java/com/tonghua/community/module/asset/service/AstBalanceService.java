package com.tonghua.community.module.asset.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstBalanceReq;
import com.tonghua.community.module.asset.api.dto.AstBalanceVO;

/**
 * 账户余额服务。
 *
 * @author tonghua
 */
public interface AstBalanceService {

    /**
     * 分页查询账户余额。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AstBalanceVO> page(AstBalanceReq req, PageQuery pageQuery);

    /**
     * 查询账户余额详情。
     *
     * @param id 主键
     * @return 详情
     */
    AstBalanceVO getDetail(Long id);

}
