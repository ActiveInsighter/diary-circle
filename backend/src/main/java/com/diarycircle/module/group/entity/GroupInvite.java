package com.diarycircle.module.group.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.diarycircle.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("group_invite")
public class GroupInvite extends BaseEntity {

    private Long groupId;
    private Long inviterId;
    private String inviteCode;
    private LocalDateTime expireAt;
    private Integer maxUses;
    private Integer usedCount;
    private Integer status;
}
