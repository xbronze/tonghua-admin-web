package com.tonghua.community.module.booking.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.booking.api.dto.CheckinRecordReq;
import com.tonghua.community.module.booking.api.dto.CheckinRecordVO;

/**
 * 核销记录服务。
 *
 * @author tonghua
 */
public interface CheckinRecordService {

    /**
     * 分页查询核销记录。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CheckinRecordVO> page(CheckinRecordReq req, PageQuery pageQuery);

    /**
     * 查询核销记录详情。
     *
     * @param id 主键
     * @return 详情
     */
    CheckinRecordVO getDetail(Long id);

}
