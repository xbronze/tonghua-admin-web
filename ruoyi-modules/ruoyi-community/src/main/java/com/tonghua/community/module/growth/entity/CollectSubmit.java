package com.tonghua.community.module.growth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 采集提交与回复实体 th_biz_collect_submit
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_collect_submit")
public class CollectSubmit extends ThBaseEntity {

    /**
     * 采集活动
     */
    private Long activityId;

    /**
     * 提交人
     */
    private Long accountId;

    /**
     * 提交类型
     */
    private String submitType;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片地址数组
     */
    private String images;

    /**
     * 状态
     */
    private String status;

    /**
     * 回复内容
     */
    private String replyContent;

    /**
     * 回复人
     */
    private Long replyBy;

    /**
     * 回复时间
     */
    private LocalDateTime replyAt;

    /**
     * 采纳后关联课程
     */
    private Long adoptCourseId;

    /**
     * 开课通知是否已发
     */
    private Integer notifiedFlag;

}
