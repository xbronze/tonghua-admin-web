package com.tonghua.community.module.trade.mapper;

import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import com.tonghua.community.module.trade.api.dto.OrderVO;
import com.tonghua.community.module.trade.entity.Order;

/**
 * 统一订单数据层。
 *
 * @author tonghua
 */
public interface OrderMapper extends BaseMapperPlus<Order, OrderVO> {
}
