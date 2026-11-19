package com.tonghua.community.module.account.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.account.api.dto.CommunityReq;
import com.tonghua.community.module.account.api.dto.CommunityVO;

import java.util.List;

/**
 * 社区（站点）服务。
 *
 * @author tonghua
 */
public interface CommunityService {

    /**
     * 分页查询社区。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 社区分页结果
     */
    PageResult<CommunityVO> page(CommunityReq req, PageQuery pageQuery);

    /**
     * 查询社区详情。
     *
     * @param id 社区主键
     * @return 社区详情
     */
    CommunityVO getDetail(Long id);

    /**
     * 新增社区。
     *
     * @param req 社区信息
     * @return 新增主键
     */
    Long createCommunity(CommunityReq req);

    /**
     * 修改社区。
     *
     * @param req 社区信息
     */
    void updateCommunity(CommunityReq req);

    /**
     * 修改社区状态。
     *
     * @param id     社区主键
     * @param status 目标状态
     */
    void updateStatus(Long id, String status);

    /**
     * 删除社区。
     *
     * @param id 社区主键
     */
    void deleteCommunity(Long id);

    /**
     * 查询启用中的社区列表（小程序选社区）。
     *
     * @return 社区列表
     */
    List<CommunityVO> listEnabled();

}
