package com.tonghua.community.web.user;

import cn.dev33.satoken.annotation.SaIgnore;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.module.account.api.dto.ChangeApplyReq;
import com.tonghua.community.module.account.api.dto.ChangeApplyVO;
import com.tonghua.community.module.account.api.dto.CommunityVO;
import com.tonghua.community.module.account.service.CommunityChangeApplyService;
import com.tonghua.community.module.account.service.CommunityService;

import java.util.List;

/**
 * 小程序社区相关接口。
 *
 * <p>微信登录尚未接入，暂以显式 accountId 参数标识当前用户。</p>
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/community")
public class UserCommunityController extends BaseController {

    private final CommunityService communityService;
    private final CommunityChangeApplyService changeApplyService;

    /**
     * 查询启用中的社区列表。
     *
     * @return 社区列表
     */
    @GetMapping("/list")
    public R<List<CommunityVO>> list() {
        return R.ok(communityService.listEnabled());
    }

    /**
     * 提交社区变更申请。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    @PostMapping("/change-apply")
    public R<Long> submitChangeApply(@Validated @RequestBody ChangeApplyReq req) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(changeApplyService.submit(req));
    }

    /**
     * 查询我的社区变更申请。
     *
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 申请分页结果
     */
    @GetMapping("/change-apply/my")
    public R<PageResult<ChangeApplyVO>> myChangeApply(@RequestParam(required = false) String status,
                                                      PageQuery pageQuery) {
        return R.ok(changeApplyService.page(ResidentLoginHelper.requireAccountId(), status, pageQuery));
    }

}
