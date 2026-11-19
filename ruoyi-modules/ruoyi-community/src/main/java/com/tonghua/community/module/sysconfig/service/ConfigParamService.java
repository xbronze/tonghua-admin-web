package com.tonghua.community.module.sysconfig.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.sysconfig.api.dto.ConfigParamReq;
import com.tonghua.community.module.sysconfig.api.dto.ConfigParamVO;

/**
 * 业务参数服务。
 *
 * @author tonghua
 */
public interface ConfigParamService {

    /**
     * 分页查询业务参数。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<ConfigParamVO> page(ConfigParamReq req, PageQuery pageQuery);

    /**
     * 查询业务参数详情。
     *
     * @param id 主键
     * @return 详情
     */
    ConfigParamVO getDetail(Long id);

    /**
     * 新增业务参数。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(ConfigParamReq req);

    /**
     * 修改业务参数。
     *
     * @param req 请求参数
     */
    void update(ConfigParamReq req);

    /**
     * 删除业务参数。
     *
     * @param id 主键
     */
    void delete(Long id);
}
