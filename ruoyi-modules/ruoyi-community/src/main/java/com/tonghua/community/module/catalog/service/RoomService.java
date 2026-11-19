package com.tonghua.community.module.catalog.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.catalog.api.dto.RoomReq;
import com.tonghua.community.module.catalog.api.dto.RoomVO;

/**
 * 场地服务。
 *
 * @author tonghua
 */
public interface RoomService {

    /**
     * 分页查询场地。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<RoomVO> page(RoomReq req, PageQuery pageQuery);

    /**
     * 查询场地详情。
     *
     * @param id 主键
     * @return 详情
     */
    RoomVO getDetail(Long id);

    /**
     * 新增场地。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(RoomReq req);

    /**
     * 修改场地。
     *
     * @param req 请求参数
     */
    void update(RoomReq req);

    /**
     * 删除场地。
     *
     * @param id 主键
     */
    void delete(Long id);

}
