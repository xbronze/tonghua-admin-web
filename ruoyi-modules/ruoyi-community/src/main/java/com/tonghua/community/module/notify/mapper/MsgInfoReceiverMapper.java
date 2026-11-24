package com.tonghua.community.module.notify.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import com.tonghua.community.module.notify.entity.MsgInfoReceiver;

/**
 * 消息接收记录数据层。
 *
 * @author tonghua
 */
public interface MsgInfoReceiverMapper extends BaseMapperPlus<MsgInfoReceiver, MsgInfoReceiver> {

    /**
     * 物理删除指定消息的接收记录（编辑指定居民、删除消息时使用，避免唯一键残留）。
     */
    @Delete("DELETE FROM th_msg_info_receiver WHERE message_id = #{messageId}")
    int physicalDeleteByMessageId(@Param("messageId") Long messageId);

}
