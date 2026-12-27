package com.diarycircle.module.diary.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.diarycircle.common.api.PageResult;
import com.diarycircle.common.api.R;
import com.diarycircle.module.diary.dto.DiaryCreateRequest;
import com.diarycircle.module.diary.dto.DiaryVO;
import com.diarycircle.module.diary.service.DiaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Diary", description = "个人与群组日记")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryService diaryService;

    @Operation(summary = "发布日记（支持私密或同步至多个群组）")
    @PostMapping("/diaries")
    public R<DiaryVO> createDiary(@Valid @RequestBody DiaryCreateRequest req) {
        return R.ok(diaryService.createDiary(StpUtil.getLoginIdAsLong(), req));
    }

    @Operation(summary = "我的日记时间轴（分页）")
    @GetMapping("/diaries/mine")
    public R<PageResult<DiaryVO>> listMyDiaries(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size
    ) {
        return R.ok(diaryService.listMyDiaries(StpUtil.getLoginIdAsLong(), page, size));
    }

    @Operation(summary = "群组日记流（分页）")
    @GetMapping("/groups/{groupId}/diaries")
    public R<PageResult<DiaryVO>> listGroupDiaries(
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size
    ) {
        return R.ok(diaryService.listGroupDiaries(StpUtil.getLoginIdAsLong(), groupId, page, size));
    }

    @Operation(summary = "获取日记详情")
    @GetMapping("/diaries/{diaryId}")
    public R<DiaryVO> getDetail(@PathVariable Long diaryId) {
        return R.ok(diaryService.getDetail(StpUtil.getLoginIdAsLong(), diaryId));
    }

    @Operation(summary = "删除日记")
    @DeleteMapping("/diaries/{diaryId}")
    public R<Void> deleteDiary(@PathVariable Long diaryId) {
        diaryService.deleteDiary(StpUtil.getLoginIdAsLong(), diaryId);
        return R.ok();
    }
}
