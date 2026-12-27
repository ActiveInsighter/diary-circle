package com.diarycircle.module.diary.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.diarycircle.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("diary")
public class Diary extends BaseEntity {

    private Long userId;
    private String title;
    private String content;
    private String mediaJson;
    private String mood;
    private String weather;
    private String tagsJson;
    private String location;
    private LocalDate diaryDate;
    private String visibility;
    private String auditStatus;
}
