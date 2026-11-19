package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.account.api.dto.ChangeApplyAuditReq;
import com.tonghua.community.module.account.api.dto.ChangeApplyVO;
import com.tonghua.community.module.account.service.CommunityChangeApplyService;

/**
 * 后台社区变更审核。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/community-change-apply")
public class AdminCommunityChangeApplyController extends BaseController {

    private final CommunityChangeApplyService changeApplyService;

    /**
     * 分页查询社区变更申请。
     *
     * @param accountId 申请人账号，可为空
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 申请分页结果
     */
    @SaCheckPermission("community:apply:list")
    @GetMapping("/list")
    public R<PageResult<ChangeApplyVO>> list(@RequestParam(required = false) Long accountId,
                                             @RequestParam(required = false) String status,
                                             PageQuery pageQuery) {
        return R.ok(changeApplyService.page(accountId, status, pageQuery));
    }

    /**
     * 审核社区变更申请。
     *
     * @param req 审核信息
     * @return 操作结果
     */
    @SaCheckPermission("community:apply:audit")
    @Log(title = "社区变更审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public R<Void> audit(@Validated @RequestBody ChangeApplyAuditReq req) {
        changeApplyService.audit(req, LoginHelper.getUserId());
        return R.ok();
    }

}
