package com.tonghua.community.module.catalog.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyReq;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;

/**
 * 调课申请服务。
 *
 * @author tonghua
 */
public interface RescheduleApplyService {

    /**
     * 分页查询调课申请。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<RescheduleApplyVO> page(RescheduleApplyReq req, PageQuery pageQuery);

    /**
     * 查询调课申请详情。
     *
     * @param id 主键
     * @return 详情
     */
    RescheduleApplyVO getDetail(Long id);

}
