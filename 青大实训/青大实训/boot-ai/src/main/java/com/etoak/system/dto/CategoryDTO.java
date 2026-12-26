package com.etoak.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 图书分类新增/编辑参数
 */
@Data
public class CategoryDTO {

    /**
     * 主键：编辑时必传，新增时不传
     */
    private Long id;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 64, message = "分类名称长度不能超过64位")
    private String name;

    /**
     * 排序值（升序，默认 0）
     */
    @Min(value = 0, message = "排序值不能小于0")
    @Max(value = 9999, message = "排序值不能超过9999")
    private Integer sort;
}
