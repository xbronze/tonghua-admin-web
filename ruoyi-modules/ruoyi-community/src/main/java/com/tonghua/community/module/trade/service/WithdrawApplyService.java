package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.WithdrawApplyReq;
import com.tonghua.community.module.trade.api.dto.WithdrawApplyVO;

/**
 * 提现申请服务。
 *
 * @author tonghua
 */
public interface WithdrawApplyService {

    /**
     * 分页查询提现申请。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<WithdrawApplyVO> page(WithdrawApplyReq req, PageQuery pageQuery);

    /**
     * 查询提现申请详情。
     *
     * @param id 主键
     * @return 详情
     */
    WithdrawApplyVO getDetail(Long id);

}
