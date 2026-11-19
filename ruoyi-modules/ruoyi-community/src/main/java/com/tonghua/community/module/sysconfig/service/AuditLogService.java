package com.tonghua.community.module.sysconfig.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.sysconfig.api.dto.AuditLogReq;
import com.tonghua.community.module.sysconfig.api.dto.AuditLogVO;

/**
 * 操作审计日志服务。
 *
 * @author tonghua
 */
public interface AuditLogService {

    /**
     * 分页查询操作审计日志。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AuditLogVO> page(AuditLogReq req, PageQuery pageQuery);

    /**
     * 查询操作审计日志详情。
     *
     * @param id 主键
     * @return 详情
     */
    AuditLogVO getDetail(Long id);

}
