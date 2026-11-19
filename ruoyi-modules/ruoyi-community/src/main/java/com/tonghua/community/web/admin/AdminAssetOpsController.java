package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.asset.service.AssetOpsService;

/**
 * 后台权益与余额操作。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/asset-ops")
public class AdminAssetOpsController extends BaseController {

    private final AssetOpsService assetOpsService;

    /**
     * 手工增减权益次数。
     *
     * @param assetId 权益账户
     * @param qty     变动次数
     * @param reason  原因
     * @return 操作结果
     */
    @SaCheckPermission("community:asset:edit")
    @Log(title = "权益调整", businessType = BusinessType.UPDATE)
    @PostMapping("/{assetId}/change")
    public R<Void> changeAsset(@PathVariable Long assetId,
                               @RequestParam Integer qty,
                               @RequestParam(required = false) String reason) {
        assetOpsService.manualChange(assetId, qty, LoginHelper.getUserId(), reason);
        return R.ok();
    }

    /**
     * 查询账户余额。
     *
     * @param accountId 账号
     * @return 余额（分）
     */
    @SaCheckPermission("community:balance:query")
    @GetMapping("/balance/{accountId}")
    public R<Long> balance(@PathVariable Long accountId) {
        return R.ok(assetOpsService.balanceOf(accountId));
    }

    /**
     * 手工调整账户余额。
     *
     * @param accountId 账号
     * @param amount    变动金额（分）
     * @param remark    备注
     * @return 操作结果
     */
    @SaCheckPermission("community:balance:edit")
    @Log(title = "余额调整", businessType = BusinessType.UPDATE)
    @PostMapping("/balance/{accountId}/change")
    public R<Void> changeBalance(@PathVariable Long accountId,
                                 @RequestParam Long amount,
                                 @RequestParam(required = false) String remark) {
        assetOpsService.changeBalance(accountId, amount, "MANUAL", "MANUAL", null, remark,
            "balance:MANUAL:" + accountId + ":" + System.nanoTime());
        return R.ok();
    }

}
