package com.tonghua.community.module.growth.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.growth.api.dto.CollectActivityReq;
import com.tonghua.community.module.growth.api.dto.CollectActivityVO;

/**
 * 需求采集活动服务。
 *
 * @author tonghua
 */
public interface CollectActivityService {

    /**
     * 分页查询需求采集活动。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CollectActivityVO> page(CollectActivityReq req, PageQuery pageQuery);

    /**
     * 查询需求采集活动详情。
     *
     * @param id 主键
     * @return 详情
     */
    CollectActivityVO getDetail(Long id);

    /**
     * 新增需求采集活动。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(CollectActivityReq req);

    /**
     * 修改需求采集活动。
     *
     * @param req 请求参数
     */
    void update(CollectActivityReq req);

    /**
     * 删除需求采集活动。
     *
     * @param id 主键
     */
    void delete(Long id);
}
