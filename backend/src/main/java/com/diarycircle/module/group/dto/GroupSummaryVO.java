package com.diarycircle.module.group.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class GroupSummaryVO {

    private Long id;
    private String name;
    private String avatarUrl;
    private String description;
    private Long ownerId;
    private String myRole;
    private long memberCount;
    private Integer maxMembers;
    private LocalDateTime createdAt;
}
