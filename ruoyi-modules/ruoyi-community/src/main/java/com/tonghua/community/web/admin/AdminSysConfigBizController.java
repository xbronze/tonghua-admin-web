package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.sysconfig.service.SysConfigBizService;

/**
 * 后台业务参数与任务日志扩展管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/sysconfig")
public class AdminSysConfigBizController extends BaseController {

    private final SysConfigBizService sysConfigBizService;

    /**
     * 读取参数值。
     *
     * @param key 参数键
     * @return 参数值
     */
    @SaCheckPermission("community:config-param:list")
    @GetMapping("/value/{key}")
    public R<String> value(@PathVariable String key) {
        return R.ok(sysConfigBizService.getValue(key));
    }

    /**
     * 标记任务失败已修复。
     *
     * @param id 记录主键
     * @return 操作结果
     */
    @SaCheckPermission("community:job-log:edit")
    @Log(title = "任务失败修复", businessType = BusinessType.UPDATE)
    @PutMapping("/job-log/{id}/fixed")
    public R<Void> fixed(@PathVariable Long id) {
        sysConfigBizService.markJobFixed(id);
        return R.ok();
    }

}
