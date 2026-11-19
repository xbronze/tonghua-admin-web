package com.tonghua.community.module.notify.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.notify.api.dto.MsgSendLogReq;
import com.tonghua.community.module.notify.api.dto.MsgSendLogVO;

/**
 * 订阅消息发送日志服务。
 *
 * @author tonghua
 */
public interface MsgSendLogService {

    /**
     * 分页查询订阅消息发送日志。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<MsgSendLogVO> page(MsgSendLogReq req, PageQuery pageQuery);

    /**
     * 查询订阅消息发送日志详情。
     *
     * @param id 主键
     * @return 详情
     */
    MsgSendLogVO getDetail(Long id);

}
