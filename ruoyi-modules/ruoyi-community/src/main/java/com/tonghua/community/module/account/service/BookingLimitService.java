package com.tonghua.community.module.account.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.account.api.dto.AppealAuditReq;
import com.tonghua.community.module.account.api.dto.AppealReq;
import com.tonghua.community.module.account.api.dto.AppealVO;
import com.tonghua.community.module.account.api.dto.BookingLimitReq;
import com.tonghua.community.module.account.api.dto.BookingLimitVO;

/**
 * 限制约课与申诉服务。
 *
 * @author tonghua
 */
public interface BookingLimitService {

    /**
     * 分页查询限制记录。
     *
     * @param accountId 账号，可为空
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 限制记录分页结果
     */
    PageResult<BookingLimitVO> page(Long accountId, String status, PageQuery pageQuery);

    /**
     * 查询账号当前生效中的限制记录。
     *
     * @param accountId 账号主键
     * @return 生效中的限制记录，无则返回 null
     */
    BookingLimitVO currentActive(Long accountId);

    /**
     * 设置限制约课。
     *
     * @param req        限制信息
     * @param operatorId 操作人
     * @return 新增主键
     */
    Long create(BookingLimitReq req, Long operatorId);

    /**
     * 解除限制约课。
     *
     * @param id         限制记录主键
     * @param operatorId 操作人
     */
    void release(Long id, Long operatorId);

    /**
     * 提交限制约课申诉。
     *
     * @param req 申诉信息
     * @return 申诉主键
     */
    Long submitAppeal(AppealReq req);

    /**
     * 分页查询申诉。
     *
     * @param accountId 账号，可为空
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 申诉分页结果
     */
    PageResult<AppealVO> pageAppeal(Long accountId, String status, PageQuery pageQuery);

    /**
     * 审核申诉。
     *
     * @param req     审核信息
     * @param auditBy 审核人
     */
    void auditAppeal(AppealAuditReq req, Long auditBy);

}
