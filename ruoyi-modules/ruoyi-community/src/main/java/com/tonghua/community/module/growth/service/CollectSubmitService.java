package com.tonghua.community.module.growth.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.growth.api.dto.CollectSubmitReq;
import com.tonghua.community.module.growth.api.dto.CollectSubmitVO;

/**
 * 采集提交与回复服务。
 *
 * @author tonghua
 */
public interface CollectSubmitService {

    /**
     * 分页查询采集提交与回复。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<CollectSubmitVO> page(CollectSubmitReq req, PageQuery pageQuery);

    /**
     * 查询采集提交与回复详情。
     *
     * @param id 主键
     * @return 详情
     */
    CollectSubmitVO getDetail(Long id);

}
