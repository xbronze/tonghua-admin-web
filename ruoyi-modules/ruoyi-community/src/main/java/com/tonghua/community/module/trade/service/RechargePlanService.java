package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.RechargePlanReq;
import com.tonghua.community.module.trade.api.dto.RechargePlanVO;

/**
 * 充值档位服务。
 *
 * @author tonghua
 */
public interface RechargePlanService {

    /**
     * 分页查询充值档位。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<RechargePlanVO> page(RechargePlanReq req, PageQuery pageQuery);

    /**
     * 查询充值档位详情。
     *
     * @param id 主键
     * @return 详情
     */
    RechargePlanVO getDetail(Long id);

    /**
     * 新增充值档位。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(RechargePlanReq req);

    /**
     * 修改充值档位。
     *
     * @param req 请求参数
     */
    void update(RechargePlanReq req);

    /**
     * 删除充值档位。
     *
     * @param id 主键
     */
    void delete(Long id);
}
