package com.diarycircle.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.diarycircle.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("`user`")
public class User extends BaseEntity {

    private String openid;
    private String unionid;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private Integer status;
}
