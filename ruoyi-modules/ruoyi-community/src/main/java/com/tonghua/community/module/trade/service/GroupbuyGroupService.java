package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.GroupbuyGroupReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyGroupVO;

/**
 * 拼团实例服务。
 *
 * @author tonghua
 */
public interface GroupbuyGroupService {

    /**
     * 分页查询拼团实例。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<GroupbuyGroupVO> page(GroupbuyGroupReq req, PageQuery pageQuery);

    /**
     * 查询拼团实例详情。
     *
     * @param id 主键
     * @return 详情
     */
    GroupbuyGroupVO getDetail(Long id);

}
