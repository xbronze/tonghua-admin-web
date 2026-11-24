package com.tonghua.community.module.notify.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.notify.api.dto.MsgInfoQueryReq;
import com.tonghua.community.module.notify.api.dto.MsgInfoSaveReq;
import com.tonghua.community.module.notify.api.dto.MsgInfoVO;
import com.tonghua.community.module.notify.api.dto.PersonalMsgReq;

import java.util.List;

/**
 * 消息服务（公告/消息统一模型）。
 *
 * @author tonghua
 */
public interface MsgInfoService {

    /**
     * 后台分页查询。
     */
    PageResult<MsgInfoVO> adminPage(MsgInfoQueryReq req, PageQuery pageQuery);

    /**
     * 后台详情（含指定居民账号回显）。
     */
    MsgInfoVO adminDetail(Long id);

    /**
     * 新增消息。
     *
     * @return 消息主键
     */
    Long create(MsgInfoSaveReq req);

    /**
     * 编辑消息（仅草稿/待发布可编辑）。
     */
    void update(MsgInfoSaveReq req);

    /**
     * 发布草稿/待发布消息：定时时间未到进入待发布，否则立即发布。
     */
    void publish(Long id);

    /**
     * 撤回消息（待发布/已发布）。
     */
    void revoke(Long id);

    /**
     * 设置/取消置顶。
     */
    void top(Long id, Integer flag);

    /**
     * 设置/取消重要信息；同范围内仅保留一条重要信息。
     */
    void important(Long id, Integer flag);

    /**
     * 删除消息（仅草稿/已撤回）。
     */
    void delete(List<Long> ids);

    /**
     * 定时任务：发布到点的待发布消息。
     */
    void publishDue();

    /**
     * 发送个人系统消息（券到期等业务事件），按去重键防重。
     *
     * @return 消息主键（已存在则返回原主键）
     */
    Long sendPersonal(PersonalMsgReq req);

    /**
     * 居民端可见消息分页。
     */
    PageResult<MsgInfoVO> userPage(Long accountId, Long communityId, String msgType, PageQuery pageQuery);

    /**
     * 居民端未读数。
     */
    long unread(Long accountId, Long communityId);

    /**
     * 居民端首页跑马灯重要信息。
     */
    MsgInfoVO importantForUser(Long communityId);

    /**
     * 居民端消息详情，校验可见性并标记已读。
     */
    MsgInfoVO userDetail(Long id, Long accountId, Long communityId);

}
