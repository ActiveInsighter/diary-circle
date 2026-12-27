package com.diarycircle.module.group.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GroupCreateRequest {

    @NotBlank(message = "群组名称不能为空")
    @Size(max = 32, message = "群组名称不能超过 32 个字符")
    private String name;

    @Size(max = 200, message = "群组简介不能超过 200 个字符")
    private String description;

    @Size(max = 512, message = "头像地址过长")
    private String avatarUrl;

    @Min(value = 2, message = "群组人数上限至少为 2 人")
    @Max(value = 200, message = "群组人数上限不能超过 200 人")
    private Integer maxMembers = 50;
}
