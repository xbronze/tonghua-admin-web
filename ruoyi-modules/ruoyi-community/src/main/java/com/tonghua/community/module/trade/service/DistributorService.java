package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.DistributorReq;
import com.tonghua.community.module.trade.api.dto.DistributorVO;

/**
 * 分销员服务。
 *
 * @author tonghua
 */
public interface DistributorService {

    /**
     * 分页查询分销员。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<DistributorVO> page(DistributorReq req, PageQuery pageQuery);

    /**
     * 查询分销员详情。
     *
     * @param id 主键
     * @return 详情
     */
    DistributorVO getDetail(Long id);

}
