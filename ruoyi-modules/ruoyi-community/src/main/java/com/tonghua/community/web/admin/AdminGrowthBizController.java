package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.growth.api.dto.CollectReplyReq;
import com.tonghua.community.module.growth.service.GrowthBizService;

import java.time.LocalDate;

/**
 * 后台需求采集与统计扩展管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/growth")
public class AdminGrowthBizController extends BaseController {

    private final GrowthBizService growthBizService;

    /**
     * 生成经营日报。
     *
     * @param date        统计日期
     * @param communityId 社区，可为空
     * @return 操作结果
     */
    @SaCheckPermission("community:stat:edit")
    @Log(title = "生成经营日报", businessType = BusinessType.INSERT)
    @PostMapping("/stat/generate")
    public R<Void> generateStat(@RequestParam LocalDate date,
                                @RequestParam(required = false) Long communityId) {
        growthBizService.generateStatDaily(date, communityId);
        return R.ok();
    }

    /**
     * 关闭采集活动。
     *
     * @param id 活动主键
     * @return 操作结果
     */
    @SaCheckPermission("community:collect:edit")
    @Log(title = "关闭采集活动", businessType = BusinessType.UPDATE)
    @PutMapping("/collect/{id}/close")
    public R<Void> closeCollect(@PathVariable Long id) {
        growthBizService.closeCollectActivity(id);
        return R.ok();
    }

    /**
     * 回复需求采集。
     *
     * @param req 回复请求
     * @return 操作结果
     */
    @SaCheckPermission("community:collect-submit:edit")
    @Log(title = "回复需求采集", businessType = BusinessType.UPDATE)
    @PutMapping("/collect-submit/reply")
    public R<Void> replyCollect(@Validated @RequestBody CollectReplyReq req) {
        if (req.getReplyBy() == null) {
            req.setReplyBy(LoginHelper.getUserId());
        }
        growthBizService.replyCollect(req);
        return R.ok();
    }

}
