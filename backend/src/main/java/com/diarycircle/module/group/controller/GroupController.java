package com.diarycircle.module.group.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.diarycircle.common.api.R;
import com.diarycircle.module.group.dto.GroupCreateRequest;
import com.diarycircle.module.group.dto.GroupSummaryVO;
import com.diarycircle.module.group.dto.InviteCreateRequest;
import com.diarycircle.module.group.dto.InvitePreviewVO;
import com.diarycircle.module.group.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Group", description = "群组与邀请管理")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @Operation(summary = "创建群组")
    @PostMapping("/groups")
    public R<GroupSummaryVO> createGroup(@Valid @RequestBody GroupCreateRequest req) {
        return R.ok(groupService.createGroup(StpUtil.getLoginIdAsLong(), req));
    }

    @Operation(summary = "我加入的群组列表")
    @GetMapping("/groups/mine")
    public R<List<GroupSummaryVO>> listMyGroups() {
        return R.ok(groupService.listMyGroups(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "生成群组邀请码")
    @PostMapping("/groups/{groupId}/invites")
    public R<InvitePreviewVO> createInvite(
            @PathVariable Long groupId,
            @Valid @RequestBody(required = false) InviteCreateRequest req
    ) {
        InviteCreateRequest safeReq = req != null ? req : new InviteCreateRequest();
        return R.ok(groupService.createInvite(StpUtil.getLoginIdAsLong(), groupId, safeReq));
    }

    @Operation(summary = "预览邀请信息（无需登录）")
    @GetMapping("/invites/{inviteCode}/preview")
    public R<InvitePreviewVO> previewInvite(@PathVariable String inviteCode) {
        return R.ok(groupService.previewInvite(inviteCode));
    }

    @Operation(summary = "通过邀请码加入群组")
    @PostMapping("/invites/{inviteCode}/join")
    public R<GroupSummaryVO> joinByInvite(@PathVariable String inviteCode) {
        return R.ok(groupService.joinByInvite(StpUtil.getLoginIdAsLong(), inviteCode));
    }
}
