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
import com.tonghua.community.module.growth.api.dto.CollectActivityReq;
import com.tonghua.community.module.growth.api.dto.CollectActivityVO;
import com.tonghua.community.module.growth.api.dto.CollectSubmitCreateReq;
import com.tonghua.community.module.growth.api.dto.CollectSubmitReq;
import com.tonghua.community.module.growth.api.dto.CollectSubmitVO;
import com.tonghua.community.module.growth.service.CollectActivityService;
import com.tonghua.community.module.growth.service.CollectSubmitService;
import com.tonghua.community.module.growth.service.GrowthBizService;

/**
 * 小程序需求采集接口。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/growth")
public class UserGrowthController extends BaseController {

    private final GrowthBizService growthBizService;
    private final CollectActivityService collectActivityService;
    private final CollectSubmitService collectSubmitService;

    /**
     * 进行中的采集活动。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 活动分页结果
     */
    @GetMapping("/collect/list")
    public R<PageResult<CollectActivityVO>> collectList(CollectActivityReq req, PageQuery pageQuery) {
        return R.ok(collectActivityService.page(req, pageQuery));
    }

    /**
     * 提交需求采集。
     *
     * @param req 提交请求
     * @return 提交记录主键
     */
    @PostMapping("/collect/submit")
    public R<Long> submit(@Validated @RequestBody CollectSubmitCreateReq req) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(growthBizService.submitCollect(req));
    }

    /**
     * 我的采集提交。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 提交分页结果
     */
    @GetMapping("/collect/my")
    public R<PageResult<CollectSubmitVO>> my(CollectSubmitReq req,
                                             PageQuery pageQuery) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(collectSubmitService.page(req, pageQuery));
    }

}
