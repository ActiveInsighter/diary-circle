package com.diarycircle.module.diary.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class DiaryVO {

    private Long id;
    private Long userId;
    private String authorNickname;
    private String authorAvatarUrl;
    private String title;
    private String content;
    private List<String> mediaKeys;
    private String mood;
    private String weather;
    private List<String> tags;
    private String location;
    private LocalDate diaryDate;
    private String visibility;
    private String auditStatus;
    private List<Long> groupIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
