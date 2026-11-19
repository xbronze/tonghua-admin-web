package com.tonghua.community.module.growth.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.growth.api.dto.StatPublicDailyReq;
import com.tonghua.community.module.growth.api.dto.StatPublicDailyVO;

/**
 * 公益服务日报服务。
 *
 * @author tonghua
 */
public interface StatPublicDailyService {

    /**
     * 分页查询公益服务日报。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<StatPublicDailyVO> page(StatPublicDailyReq req, PageQuery pageQuery);

    /**
     * 查询公益服务日报详情。
     *
     * @param id 主键
     * @return 详情
     */
    StatPublicDailyVO getDetail(Long id);

    /**
     * 新增公益服务日报。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(StatPublicDailyReq req);

    /**
     * 修改公益服务日报。
     *
     * @param req 请求参数
     */
    void update(StatPublicDailyReq req);

    /**
     * 删除公益服务日报。
     *
     * @param id 主键
     */
    void delete(Long id);
}
