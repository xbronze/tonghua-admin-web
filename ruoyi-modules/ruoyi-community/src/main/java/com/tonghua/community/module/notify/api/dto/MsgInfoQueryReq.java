package com.tonghua.community.module.notify.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 消息后台分页查询条件。
 *
 * @author tonghua
 */
@Data
public class MsgInfoQueryReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String title;

    private String msgType;

    private String status;

    private String scopeType;

}
