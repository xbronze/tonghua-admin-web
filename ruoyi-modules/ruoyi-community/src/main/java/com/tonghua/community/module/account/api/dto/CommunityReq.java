package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import com.tonghua.community.module.account.entity.Community;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 社区新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Community.class, reverseConvertGenerate = false)
public class CommunityReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 社区编号（创建时必填，唯一，创建后不可修改）
     */
    @NotBlank(message = "社区编号不能为空")
    @Size(max = 32, message = "社区编号不能超过 {max} 个字符")
    private String communityCode;

    /**
     * 社区名称
     */
    @NotBlank(message = "社区名称不能为空")
    @Size(max = 64, message = "社区名称不能超过 {max} 个字符")
    private String name;

    /**
     * 地址
     */
    @NotBlank(message = "社区地址不能为空")
    @Size(max = 255, message = "社区地址不能超过 {max} 个字符")
    private String address;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

    /**
     * 备注
     */
    @Size(max = 255, message = "备注不能超过 {max} 个字符")
    private String remark;

}
