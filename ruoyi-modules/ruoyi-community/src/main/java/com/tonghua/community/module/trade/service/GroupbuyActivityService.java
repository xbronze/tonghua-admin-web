package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.GroupbuyActivityReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyActivityVO;

/**
 * 团购活动服务。
 *
 * @author tonghua
 */
public interface GroupbuyActivityService {

    /**
     * 分页查询团购活动。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<GroupbuyActivityVO> page(GroupbuyActivityReq req, PageQuery pageQuery);

    /**
     * 查询团购活动详情。
     *
     * @param id 主键
     * @return 详情
     */
    GroupbuyActivityVO getDetail(Long id);

    /**
     * 新增团购活动。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(GroupbuyActivityReq req);

    /**
     * 修改团购活动。
     *
     * @param req 请求参数
     */
    void update(GroupbuyActivityReq req);

    /**
     * 删除团购活动。
     *
     * @param id 主键
     */
    void delete(Long id);
}
