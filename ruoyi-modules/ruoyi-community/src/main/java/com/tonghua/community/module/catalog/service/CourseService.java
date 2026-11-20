package com.tonghua.community.module.catalog.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseVO;

import java.util.Set;

/**
 * 课程服务。
 *
 * @author tonghua
 */
public interface CourseService {

    /**
     * 分页查询课程。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CourseVO> page(CourseReq req, PageQuery pageQuery);

    /**
     * 查询课程详情。
     *
     * @param id 主键
     * @return 详情
     */
    CourseVO getDetail(Long id);

    /**
     * 新增课程。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(CourseReq req);

    /**
     * 修改课程。
     *
     * @param req 请求参数
     */
    void update(CourseReq req);

    /**
     * 删除课程。
     *
     * @param id 主键
     */
    void delete(Long id);

    /**
     * 查询课程配置的可用卡种商品 ID 集合。
     *
     * <p>优先读取结构化关联表 th_course_card；关联表为空时回退解析
     * {@code Course.cardTypes} CSV 字段，兼容尚未回填的存量数据。</p>
     *
     * @param courseId 课程 ID
     * @return 卡种商品 ID 集合（课程不存在抛异常）
     */
    Set<Long> listCardProductIds(Long courseId);

}
