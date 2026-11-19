package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.AssetProductReq;
import com.tonghua.community.module.trade.api.dto.AssetProductVO;

/**
 * 卡种商品服务。
 *
 * @author tonghua
 */
public interface AssetProductService {

    /**
     * 分页查询卡种商品。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AssetProductVO> page(AssetProductReq req, PageQuery pageQuery);

    /**
     * 查询卡种商品详情。
     *
     * @param id 主键
     * @return 详情
     */
    AssetProductVO getDetail(Long id);

    /**
     * 新增卡种商品。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(AssetProductReq req);

    /**
     * 修改卡种商品。
     *
     * @param req 请求参数
     */
    void update(AssetProductReq req);

    /**
     * 删除卡种商品。
     *
     * @param id 主键
     */
    void delete(Long id);
}
