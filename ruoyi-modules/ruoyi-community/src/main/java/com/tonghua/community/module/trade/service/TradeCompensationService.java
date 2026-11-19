package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.TradeCompensationReq;
import com.tonghua.community.module.trade.api.dto.TradeCompensationVO;

/**
 * 交易补偿队列服务。
 *
 * @author tonghua
 */
public interface TradeCompensationService {

    /**
     * 分页查询交易补偿队列。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<TradeCompensationVO> page(TradeCompensationReq req, PageQuery pageQuery);

    /**
     * 查询交易补偿队列详情。
     *
     * @param id 主键
     * @return 详情
     */
    TradeCompensationVO getDetail(Long id);

}
