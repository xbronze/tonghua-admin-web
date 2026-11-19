package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.PaymentRecordReq;
import com.tonghua.community.module.trade.api.dto.PaymentRecordVO;

/**
 * 支付单服务。
 *
 * @author tonghua
 */
public interface PaymentRecordService {

    /**
     * 分页查询支付单。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<PaymentRecordVO> page(PaymentRecordReq req, PageQuery pageQuery);

    /**
     * 查询支付单详情。
     *
     * @param id 主键
     * @return 详情
     */
    PaymentRecordVO getDetail(Long id);

}
