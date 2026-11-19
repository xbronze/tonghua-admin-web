package com.tonghua.community.module.growth.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.growth.api.dto.StatDailyReq;
import com.tonghua.community.module.growth.api.dto.StatDailyVO;

/**
 * 经营日报服务。
 *
 * @author tonghua
 */
public interface StatDailyService {

    /**
     * 分页查询经营日报。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<StatDailyVO> page(StatDailyReq req, PageQuery pageQuery);

    /**
     * 查询经营日报详情。
     *
     * @param id 主键
     * @return 详情
     */
    StatDailyVO getDetail(Long id);

}
