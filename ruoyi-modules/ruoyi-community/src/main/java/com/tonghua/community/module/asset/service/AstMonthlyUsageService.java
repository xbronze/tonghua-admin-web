package com.tonghua.community.module.asset.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstMonthlyUsageReq;
import com.tonghua.community.module.asset.api.dto.AstMonthlyUsageVO;

/**
 * 月卡日用量服务。
 *
 * @author tonghua
 */
public interface AstMonthlyUsageService {

    /**
     * 分页查询月卡日用量。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AstMonthlyUsageVO> page(AstMonthlyUsageReq req, PageQuery pageQuery);

    /**
     * 查询月卡日用量详情。
     *
     * @param id 主键
     * @return 详情
     */
    AstMonthlyUsageVO getDetail(Long id);

}
