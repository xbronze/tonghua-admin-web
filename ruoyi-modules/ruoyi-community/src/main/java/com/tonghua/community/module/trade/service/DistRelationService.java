package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.trade.api.dto.DistRelationReq;
import com.tonghua.community.module.trade.api.dto.DistRelationVO;

/**
 * 分销关系服务。
 *
 * @author tonghua
 */
public interface DistRelationService {

    /**
     * 分页查询分销关系。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<DistRelationVO> page(DistRelationReq req, PageQuery pageQuery);

    /**
     * 查询分销关系详情。
     *
     * @param id 主键
     * @return 详情
     */
    DistRelationVO getDetail(Long id);

}
