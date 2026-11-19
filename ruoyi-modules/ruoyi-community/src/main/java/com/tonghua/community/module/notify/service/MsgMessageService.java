package com.tonghua.community.module.notify.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.notify.api.dto.MsgMessageReq;
import com.tonghua.community.module.notify.api.dto.MsgMessageVO;

/**
 * 端内消息服务。
 *
 * @author tonghua
 */
public interface MsgMessageService {

    /**
     * 分页查询端内消息。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<MsgMessageVO> page(MsgMessageReq req, PageQuery pageQuery);

    /**
     * 查询端内消息详情。
     *
     * @param id 主键
     * @return 详情
     */
    MsgMessageVO getDetail(Long id);

}
