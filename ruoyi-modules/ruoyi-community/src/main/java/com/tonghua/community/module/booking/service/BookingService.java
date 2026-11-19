package com.tonghua.community.module.booking.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.booking.api.dto.BookingReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;

/**
 * 预约服务。
 *
 * @author tonghua
 */
public interface BookingService {

    /**
     * 分页查询预约。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<BookingVO> page(BookingReq req, PageQuery pageQuery);

    /**
     * 查询预约详情。
     *
     * @param id 主键
     * @return 详情
     */
    BookingVO getDetail(Long id);

}
