package com.tonghua.community.module.account.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.account.api.dto.TeacherAccountOptionVO;
import com.tonghua.community.module.account.api.dto.TeacherReq;
import com.tonghua.community.module.account.api.dto.TeacherVO;

import java.util.List;

/**
 * 老师档案服务。
 *
 * @author tonghua
 */
public interface TeacherService {

    /**
     * 分页查询老师档案。
     *
     * @param communityId 社区，可为空
     * @param keyword     姓名/手机号关键字，可为空
     * @param status      状态，可为空
     * @param pageQuery   分页参数
     * @return 老师分页结果
     */
    PageResult<TeacherVO> page(Long communityId, String keyword, String status, PageQuery pageQuery);

    /**
     * 搜索可绑定的居民账号选项。
     *
     * @param id      账号主键（精确查询，用于编辑回显），可为空
     * @param keyword 姓名/手机号关键字，可为空
     * @return 账号选项列表
     */
    List<TeacherAccountOptionVO> listAccountOptions(Long id, String keyword);

    /**
     * 查询老师详情。
     *
     * @param id 老师主键
     * @return 老师详情
     */
    TeacherVO getDetail(Long id);

    /**
     * 新增老师档案。
     *
     * @param req 老师信息
     * @return 新增主键
     */
    Long create(TeacherReq req);

    /**
     * 修改老师档案。
     *
     * @param req 老师信息
     */
    void update(TeacherReq req);

    /**
     * 修改老师状态。
     *
     * @param id     老师主键
     * @param status 目标状态
     */
    void updateStatus(Long id, String status);

    /**
     * 删除老师档案。
     *
     * @param id 老师主键
     */
    void delete(Long id);

}
