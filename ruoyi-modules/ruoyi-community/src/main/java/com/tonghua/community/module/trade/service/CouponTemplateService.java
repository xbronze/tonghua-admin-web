package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.CouponTemplateReq;
import com.tonghua.community.module.trade.api.dto.CouponTemplateVO;

/**
 * 券模板服务。
 *
 * @author tonghua
 */
public interface CouponTemplateService {

    /**
     * 分页查询券模板。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CouponTemplateVO> page(CouponTemplateReq req, PageQuery pageQuery);

    /**
     * 查询券模板详情。
     *
     * @param id 主键
     * @return 详情
     */
    CouponTemplateVO getDetail(Long id);

    /**
     * 新增券模板。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(CouponTemplateReq req);

    /**
     * 修改券模板。
     *
     * @param req 请求参数
     */
    void update(CouponTemplateReq req);

    /**
     * 删除券模板。
     *
     * @param id 主键
     */
    void delete(Long id);
}
