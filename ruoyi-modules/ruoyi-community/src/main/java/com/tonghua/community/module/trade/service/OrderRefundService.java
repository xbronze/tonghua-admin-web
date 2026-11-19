package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.OrderRefundReq;
import com.tonghua.community.module.trade.api.dto.OrderRefundVO;

/**
 * 退款单服务。
 *
 * @author tonghua
 */
public interface OrderRefundService {

    /**
     * 分页查询退款单。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<OrderRefundVO> page(OrderRefundReq req, PageQuery pageQuery);

    /**
     * 查询退款单详情。
     *
     * @param id 主键
     * @return 详情
     */
    OrderRefundVO getDetail(Long id);

}
