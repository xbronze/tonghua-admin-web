package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.OrderReq;
import com.tonghua.community.module.trade.api.dto.OrderVO;

/**
 * 统一订单服务。
 *
 * @author tonghua
 */
public interface OrderService {

    /**
     * 分页查询统一订单。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<OrderVO> page(OrderReq req, PageQuery pageQuery);

    /**
     * 查询统一订单详情。
     *
     * @param id 主键
     * @return 详情
     */
    OrderVO getDetail(Long id);

}
