package com.tonghua.community.web.user;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.module.asset.api.dto.AstAccountReq;
import com.tonghua.community.module.asset.api.dto.AstAccountVO;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowReq;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowVO;
import com.tonghua.community.module.asset.api.dto.AstFlowReq;
import com.tonghua.community.module.asset.api.dto.AstFlowVO;
import com.tonghua.community.module.asset.service.AstAccountService;
import com.tonghua.community.module.asset.service.AstBalanceFlowService;
import com.tonghua.community.module.asset.service.AstFlowService;
import com.tonghua.community.module.asset.service.AssetOpsService;

/**
 * 小程序权益与余额接口。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/asset")
public class UserAssetController extends BaseController {

    private final AstAccountService assetAccountService;
    private final AstFlowService assetFlowService;
    private final AstBalanceFlowService balanceFlowService;
    private final AssetOpsService assetOpsService;

    /**
     * 查询我的权益账户。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 权益分页结果
     */
    @GetMapping("/list")
    public R<PageResult<AstAccountVO>> list(AstAccountReq req, PageQuery pageQuery) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(assetAccountService.page(req, pageQuery));
    }

    /**
     * 查询我的权益流水。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 权益流水分页结果
     */
    @GetMapping("/flow")
    public R<PageResult<AstFlowVO>> flow(AstFlowReq req, PageQuery pageQuery) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(assetFlowService.page(req, pageQuery));
    }

    /**
     * 查询我的余额流水。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 余额流水分页结果
     */
    @GetMapping("/balance/flow")
    public R<PageResult<AstBalanceFlowVO>> balanceFlow(AstBalanceFlowReq req, PageQuery pageQuery) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(balanceFlowService.page(req, pageQuery));
    }

    /**
     * 查询我的余额。
     *
     * @return 余额（分）
     */
    @GetMapping("/balance")
    public R<Long> balance() {
        return R.ok(assetOpsService.balanceOf(ResidentLoginHelper.requireAccountId()));
    }

}
