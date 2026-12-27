package com.diarycircle.module.diary.dto;

import com.diarycircle.common.constant.DiaryConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class DiaryCreateRequest {

    @Size(max = 120, message = "标题不能超过 120 个字符")
    private String title;

    @NotBlank(message = "日记正文不能为空")
    @Size(max = 10000, message = "日记正文不能超过 10000 个字符")
    private String content;

    private List<String> mediaKeys;

    @Size(max = 32, message = "心情标签过长")
    private String mood;

    @Size(max = 32, message = "天气标签过长")
    private String weather;

    private List<String> tags;

    @Size(max = 128, message = "位置信息过长")
    private String location;

    private LocalDate diaryDate;

    /**
     * PRIVATE or GROUP
     */
    private String visibility = DiaryConstants.VISIBILITY_PRIVATE;

    /**
     * Target group IDs when visibility == GROUP
     */
    private List<Long> groupIds;
}
