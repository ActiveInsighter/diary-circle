package com.diarycircle.module.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserProfileUpdateRequest {

    @Size(min = 1, max = 32, message = "昵称长度需在 1~32 个字符之间")
    private String nickname;

    @Size(max = 512, message = "头像地址过长")
    private String avatarUrl;

    @Size(max = 120, message = "简介长度不能超过 120 个字符")
    private String bio;
}
