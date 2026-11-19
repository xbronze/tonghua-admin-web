package com.tonghua.community.module.catalog.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.catalog.api.dto.CourseSessionReq;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;

/**
 * 时段/班期课次服务。
 *
 * @author tonghua
 */
public interface CourseSessionService {

    /**
     * 分页查询时段/班期课次。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CourseSessionVO> page(CourseSessionReq req, PageQuery pageQuery);

    /**
     * 查询时段/班期课次详情。
     *
     * @param id 主键
     * @return 详情
     */
    CourseSessionVO getDetail(Long id);

    /**
     * 新增时段/班期课次。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(CourseSessionReq req);

    /**
     * 修改时段/班期课次。
     *
     * @param req 请求参数
     */
    void update(CourseSessionReq req);

    /**
     * 删除时段/班期课次。
     *
     * @param id 主键
     */
    void delete(Long id);
}
