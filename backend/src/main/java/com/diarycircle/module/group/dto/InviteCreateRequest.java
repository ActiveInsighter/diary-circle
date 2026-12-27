package com.diarycircle.module.group.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class InviteCreateRequest {

    @Min(value = 1, message = "有效期至少 1 小时")
    @Max(value = 720, message = "有效期最长 30 天（720 小时）")
    private Integer expireHours = 168;

    @Min(value = 0, message = "使用次数不能为负数（0 表示不限次数）")
    @Max(value = 200, message = "单次邀请上限不能超过 200 人")
    private Integer maxUses = 20;
}
