package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.GroupbuyOrderReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyOrderVO;

/**
 * 团购订单服务。
 *
 * @author tonghua
 */
public interface GroupbuyOrderService {

    /**
     * 分页查询团购订单。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<GroupbuyOrderVO> page(GroupbuyOrderReq req, PageQuery pageQuery);

    /**
     * 查询团购订单详情。
     *
     * @param id 主键
     * @return 详情
     */
    GroupbuyOrderVO getDetail(Long id);

}
