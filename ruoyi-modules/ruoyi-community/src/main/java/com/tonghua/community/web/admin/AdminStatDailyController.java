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
import com.tonghua.community.module.growth.api.dto.StatDailyReq;
import com.tonghua.community.module.growth.api.dto.StatDailyVO;
import com.tonghua.community.module.growth.service.StatDailyService;

/**
 * 后台经营日报管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/stat")
public class AdminStatDailyController extends BaseController {

    private final StatDailyService service;

    /**
     * 分页查询经营日报。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:stat:list")
    @GetMapping("/list")
    public R<PageResult<StatDailyVO>> list(StatDailyReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询经营日报详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:stat:query")
    @GetMapping("/{id}")
    public R<StatDailyVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
