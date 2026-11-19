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
import com.tonghua.community.module.catalog.api.dto.RoomReq;
import com.tonghua.community.module.catalog.api.dto.RoomVO;
import com.tonghua.community.module.catalog.service.RoomService;

/**
 * 后台场地管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/room")
public class AdminRoomController extends BaseController {

    private final RoomService service;

    /**
     * 分页查询场地。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:room:list")
    @GetMapping("/list")
    public R<PageResult<RoomVO>> list(RoomReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询场地详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:room:query")
    @GetMapping("/{id}")
    public R<RoomVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增场地。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:room:add")
    @Log(title = "场地", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody RoomReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改场地。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:room:edit")
    @Log(title = "场地", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody RoomReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除场地。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:room:remove")
    @Log(title = "场地", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
