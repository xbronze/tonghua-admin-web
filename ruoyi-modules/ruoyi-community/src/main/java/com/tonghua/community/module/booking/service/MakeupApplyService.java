package com.tonghua.community.module.booking.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.booking.api.dto.MakeupApplyReq;
import com.tonghua.community.module.booking.api.dto.MakeupApplyVO;

/**
 * 补核销申请服务。
 *
 * @author tonghua
 */
public interface MakeupApplyService {

    /**
     * 分页查询补核销申请。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<MakeupApplyVO> page(MakeupApplyReq req, PageQuery pageQuery);

    /**
     * 查询补核销申请详情。
     *
     * @param id 主键
     * @return 详情
     */
    MakeupApplyVO getDetail(Long id);

}
