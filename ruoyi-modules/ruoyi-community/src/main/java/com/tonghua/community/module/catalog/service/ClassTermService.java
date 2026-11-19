package com.tonghua.community.module.catalog.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.catalog.api.dto.ClassTermReq;
import com.tonghua.community.module.catalog.api.dto.ClassTermVO;

/**
 * 班期服务。
 *
 * @author tonghua
 */
public interface ClassTermService {

    /**
     * 分页查询班期。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<ClassTermVO> page(ClassTermReq req, PageQuery pageQuery);

    /**
     * 查询班期详情。
     *
     * @param id 主键
     * @return 详情
     */
    ClassTermVO getDetail(Long id);

    /**
     * 新增班期。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(ClassTermReq req);

    /**
     * 修改班期。
     *
     * @param req 请求参数
     */
    void update(ClassTermReq req);

    /**
     * 删除班期。
     *
     * @param id 主键
     */
    void delete(Long id);
}
