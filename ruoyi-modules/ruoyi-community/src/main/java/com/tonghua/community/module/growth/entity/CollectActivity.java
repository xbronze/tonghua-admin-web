package com.tonghua.community.module.growth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 需求采集活动实体 th_biz_collect_activity
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_collect_activity")
public class CollectActivity extends ThBaseEntity {

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 标题
     */
    private String title;

    /**
     * 说明
     */
    private String intro;

    /**
     * 类型：COMPLAINT/SUGGESTION/COURSE/SERVICE/ACTIVITY
     */
    private String collectType;

    /**
     * 图片数量上限
     */
    private Integer imageLimit;

    /**
     * 截止时间
     */
    private LocalDateTime deadline;

    /**
     * 状态：ONGOING/CLOSED
     */
    private String status;

    /**
     * 发布人
     */
    private Long publishedBy;

}
