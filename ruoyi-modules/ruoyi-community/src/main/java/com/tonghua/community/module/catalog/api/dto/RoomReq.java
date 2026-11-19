package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.Room;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 场地新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Room.class, reverseConvertGenerate = false)
public class RoomReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 所属社区
     */
    @NotNull(message = "所属社区不能为空")
    private Long communityId;

    /**
     * 场地名称
     */
    @NotBlank(message = "场地名称不能为空")
    private String name;

    /**
     * 场地容纳人数
     */
    @NotNull(message = "容纳人数不能为空")
    @Min(value = 1, message = "容纳人数必须大于 0")
    private Integer capacity;

    /**
     * 位置（楼栋/楼层/房间号）
     */
    private String location;

    /**
     * 状态：ENABLED 启用 / DISABLED 停用
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
