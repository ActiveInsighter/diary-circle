package com.diarycircle.module.group.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InvitePreviewVO {

    private String inviteCode;
    private Long groupId;
    private String groupName;
    private String groupAvatarUrl;
    private String groupDescription;
    private long memberCount;
    private Integer maxMembers;
    private boolean valid;
    private LocalDateTime expireAt;
}
