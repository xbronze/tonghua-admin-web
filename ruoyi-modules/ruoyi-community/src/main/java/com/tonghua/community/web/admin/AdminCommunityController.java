package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.account.api.dto.CommunityReq;
import com.tonghua.community.module.account.api.dto.CommunityVO;
import com.tonghua.community.module.account.service.CommunityService;

import java.util.List;

/**
 * 后台社区管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/community")
public class AdminCommunityController extends BaseController {

    private final CommunityService communityService;

    /**
     * 分页查询社区。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 社区分页结果
     */
    @SaCheckPermission("community:community:list")
    @GetMapping("/list")
    public R<PageResult<CommunityVO>> list(CommunityReq req, PageQuery pageQuery) {
        return R.ok(communityService.page(req, pageQuery));
    }

    /**
     * 查询社区详情。
     *
     * @param id 社区主键
     * @return 社区详情
     */
    @SaCheckPermission("community:community:query")
    @GetMapping("/{id}")
    public R<CommunityVO> getInfo(@PathVariable Long id) {
        return R.ok(communityService.getDetail(id));
    }

    /**
     * 新增社区。
     *
     * @param req 社区信息
     * @return 新增主键
     */
    @SaCheckPermission("community:community:add")
    @Log(title = "社区管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody CommunityReq req) {
        return R.ok(communityService.createCommunity(req));
    }

    /**
     * 修改社区。
     *
     * @param req 社区信息
     * @return 操作结果
     */
    @SaCheckPermission("community:community:edit")
    @Log(title = "社区管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody CommunityReq req) {
        communityService.updateCommunity(req);
        return R.ok();
    }

    /**
     * 修改社区状态。
     *
     * @param id     社区主键
     * @param status 目标状态
     * @return 操作结果
     */
    @SaCheckPermission("community:community:edit")
    @Log(title = "社区管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status/{status}")
    public R<Void> changeStatus(@PathVariable Long id, @PathVariable String status) {
        communityService.updateStatus(id, status);
        return R.ok();
    }

    /**
     * 删除社区。
     *
     * @param id 社区主键
     * @return 操作结果
     */
    @SaCheckPermission("community:community:remove")
    @Log(title = "社区管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        communityService.deleteCommunity(id);
        return R.ok();
    }

    /**
     * 查询所有启用中的社区（下拉选择用）。
     *
     * @return 社区列表
     */
    @GetMapping("/list-enabled")
    public R<List<CommunityVO>> listEnabled() {
        return R.ok(communityService.listEnabled());
    }

}
