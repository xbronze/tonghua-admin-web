package com.tonghua.community.module.account.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.account.api.dto.ChangeApplyAuditReq;
import com.tonghua.community.module.account.api.dto.ChangeApplyReq;
import com.tonghua.community.module.account.api.dto.ChangeApplyVO;

/**
 * 社区变更申请服务。
 *
 * @author tonghua
 */
public interface CommunityChangeApplyService {

    /**
     * 提交社区变更申请。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    Long submit(ChangeApplyReq req);

    /**
     * 分页查询变更申请。
     *
     * @param accountId 申请人账号，可为空
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 申请分页结果
     */
    PageResult<ChangeApplyVO> page(Long accountId, String status, PageQuery pageQuery);

    /**
     * 审核变更申请。
     *
     * @param req     审核信息
     * @param auditBy 审核人
     */
    void audit(ChangeApplyAuditReq req, Long auditBy);

}
