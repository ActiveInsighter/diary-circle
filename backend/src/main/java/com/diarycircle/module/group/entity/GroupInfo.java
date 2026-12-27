package com.diarycircle.module.group.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.diarycircle.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_info")
public class GroupInfo extends BaseEntity {

    private String name;
    private String avatarUrl;
    private String description;
    private Long ownerId;
    private Integer maxMembers;
    private Integer status;
}
