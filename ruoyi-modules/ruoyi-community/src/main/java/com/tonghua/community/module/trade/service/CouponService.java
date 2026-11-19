package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.CouponReq;
import com.tonghua.community.module.trade.api.dto.CouponVO;

/**
 * 用户券服务。
 *
 * @author tonghua
 */
public interface CouponService {

    /**
     * 分页查询用户券。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CouponVO> page(CouponReq req, PageQuery pageQuery);

    /**
     * 查询用户券详情。
     *
     * @param id 主键
     * @return 详情
     */
    CouponVO getDetail(Long id);

}
