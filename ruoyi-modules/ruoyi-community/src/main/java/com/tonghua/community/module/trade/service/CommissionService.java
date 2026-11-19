package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.CommissionReq;
import com.tonghua.community.module.trade.api.dto.CommissionVO;

/**
 * 佣金服务。
 *
 * @author tonghua
 */
public interface CommissionService {

    /**
     * 分页查询佣金。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CommissionVO> page(CommissionReq req, PageQuery pageQuery);

    /**
     * 查询佣金详情。
     *
     * @param id 主键
     * @return 详情
     */
    CommissionVO getDetail(Long id);

}
