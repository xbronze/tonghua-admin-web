package com.tonghua.community.module.notify.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.notify.api.dto.MsgTemplateReq;
import com.tonghua.community.module.notify.api.dto.MsgTemplateVO;

/**
 * 消息模板与开关服务。
 *
 * @author tonghua
 */
public interface MsgTemplateService {

    /**
     * 分页查询消息模板与开关。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<MsgTemplateVO> page(MsgTemplateReq req, PageQuery pageQuery);

    /**
     * 查询消息模板与开关详情。
     *
     * @param id 主键
     * @return 详情
     */
    MsgTemplateVO getDetail(Long id);

    /**
     * 新增消息模板与开关。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    Long create(MsgTemplateReq req);

    /**
     * 修改消息模板与开关。
     *
     * @param req 请求参数
     */
    void update(MsgTemplateReq req);

    /**
     * 删除消息模板与开关。
     *
     * @param id 主键
     */
    void delete(Long id);

    /**
     * 切换模板开关。
     *
     * @param id          模板主键
     * @param enabledFlag 开关
     */
    void toggle(Long id, Integer enabledFlag);
}
