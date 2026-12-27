package com.diarycircle.module.diary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("diary_group_rel")
public class DiaryGroupRel implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long diaryId;
    private Long groupId;
    private LocalDateTime createdAt;
}
