package com.tonghua.community.module.notify.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import com.tonghua.community.module.notify.api.dto.MsgInfoVO;
import com.tonghua.community.module.notify.entity.MsgInfo;

/**
 * 消息主表数据层。
 *
 * @author tonghua
 */
public interface MsgInfoMapper extends BaseMapperPlus<MsgInfo, MsgInfoVO> {

    /**
     * 居民端可见消息分页：全部/本社区/指定本人，附已读状态，置顶优先按发布时间倒序。
     */
    @Select("""
        <script>
        SELECT m.*, r.read_flag AS read_flag, r.read_at AS read_at
        FROM th_msg_info m
        LEFT JOIN th_msg_info_receiver r
          ON r.message_id = m.id AND r.account_id = #{accountId} AND r.del_flag = 0
        WHERE m.del_flag = 0 AND m.status = 'PUBLISHED'
          AND (m.scope_type = 'ALL'
               OR (m.scope_type = 'COMMUNITY' AND m.community_id = #{communityId})
               OR (m.scope_type = 'USERS' AND r.id IS NOT NULL))
          <if test="msgType != null and msgType != ''">
          AND m.msg_type = #{msgType}
          </if>
        ORDER BY m.top_flag DESC, m.publish_time DESC, m.id DESC
        </script>
        """)
    Page<MsgInfoVO> selectUserPage(Page<MsgInfoVO> page,
                                   @Param("accountId") Long accountId,
                                   @Param("communityId") Long communityId,
                                   @Param("msgType") String msgType);

    /**
     * 居民端未读消息数。
     */
    @Select("""
        <script>
        SELECT COUNT(1)
        FROM th_msg_info m
        LEFT JOIN th_msg_info_receiver r
          ON r.message_id = m.id AND r.account_id = #{accountId} AND r.del_flag = 0
        WHERE m.del_flag = 0 AND m.status = 'PUBLISHED'
          AND (m.scope_type = 'ALL'
               OR (m.scope_type = 'COMMUNITY' AND m.community_id = #{communityId})
               OR (m.scope_type = 'USERS' AND r.id IS NOT NULL))
          AND (r.id IS NULL OR r.read_flag = 0)
        </script>
        """)
    Long selectUnreadCount(@Param("accountId") Long accountId,
                           @Param("communityId") Long communityId);

    /**
     * 居民端首页跑马灯重要信息：本社区的重要信息优先于全员重要信息。
     */
    @Select("""
        SELECT m.*
        FROM th_msg_info m
        WHERE m.del_flag = 0 AND m.status = 'PUBLISHED' AND m.important_flag = 1
          AND (m.scope_type = 'ALL'
               OR (m.scope_type = 'COMMUNITY' AND m.community_id = #{communityId}))
        ORDER BY (m.scope_type = 'COMMUNITY') DESC, m.publish_time DESC, m.id DESC
        LIMIT 1
        """)
    MsgInfo selectImportant(@Param("communityId") Long communityId);

}
