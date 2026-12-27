package com.diarycircle.module.group.service;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.diarycircle.common.api.ResultCode;
import com.diarycircle.common.constant.DiaryConstants;
import com.diarycircle.common.exception.BizException;
import com.diarycircle.module.group.dto.GroupCreateRequest;
import com.diarycircle.module.group.dto.GroupSummaryVO;
import com.diarycircle.module.group.dto.InviteCreateRequest;
import com.diarycircle.module.group.dto.InvitePreviewVO;
import com.diarycircle.module.group.entity.GroupInfo;
import com.diarycircle.module.group.entity.GroupInvite;
import com.diarycircle.module.group.entity.GroupMember;
import com.diarycircle.module.group.mapper.GroupInfoMapper;
import com.diarycircle.module.group.mapper.GroupInviteMapper;
import com.diarycircle.module.group.mapper.GroupMemberMapper;
import com.diarycircle.module.user.entity.User;
import com.diarycircle.module.user.service.UserService;
import com.diarycircle.module.wx.service.WxSecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private static final String INVITE_CHARSET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final GroupInfoMapper groupInfoMapper;
    private final GroupMemberMapper groupMemberMapper;
    private final GroupInviteMapper groupInviteMapper;
    private final UserService userService;
    private final WxSecurityService wxSecurityService;

    @Transactional(rollbackFor = Exception.class)
    public GroupSummaryVO createGroup(Long userId, GroupCreateRequest req) {
        User user = userService.getRequiredById(userId);
        wxSecurityService.assertTextSafe(user.getOpenid(), req.getName(), 1);
        wxSecurityService.assertTextSafe(user.getOpenid(), req.getDescription(), 1);

        GroupInfo group = new GroupInfo();
        group.setName(req.getName().trim());
        group.setDescription(req.getDescription() != null ? req.getDescription().trim() : null);
        group.setAvatarUrl(req.getAvatarUrl());
        group.setOwnerId(userId);
        group.setMaxMembers(req.getMaxMembers() != null ? req.getMaxMembers() : 50);
        group.setStatus(1);
        groupInfoMapper.insert(group);

        GroupMember owner = new GroupMember();
        owner.setGroupId(group.getId());
        owner.setUserId(userId);
        owner.setRole(DiaryConstants.ROLE_OWNER);
        owner.setJoinedAt(LocalDateTime.now());
        groupMemberMapper.insert(owner);

        return GroupSummaryVO.builder()
                .id(group.getId())
                .name(group.getName())
                .avatarUrl(group.getAvatarUrl())
                .description(group.getDescription())
                .ownerId(group.getOwnerId())
                .myRole(DiaryConstants.ROLE_OWNER)
                .memberCount(1)
                .maxMembers(group.getMaxMembers())
                .createdAt(group.getCreatedAt())
                .build();
    }

    public List<GroupSummaryVO> listMyGroups(Long userId) {
        List<GroupMember> memberships = groupMemberMapper.selectList(new LambdaQueryWrapper<GroupMember>()
                .eq(GroupMember::getUserId, userId)
                .orderByDesc(GroupMember::getJoinedAt));
        if (memberships.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> roleMap = memberships.stream()
                .collect(Collectors.toMap(GroupMember::getGroupId, GroupMember::getRole, (a, b) -> a));
        List<Long> groupIds = memberships.stream().map(GroupMember::getGroupId).toList();
        List<GroupInfo> groups = groupInfoMapper.selectByIds(groupIds);
        Map<Long, GroupInfo> groupMap = groups.stream()
                .filter(g -> g.getStatus() == null || g.getStatus() == 1)
                .collect(Collectors.toMap(GroupInfo::getId, g -> g));

        return groupIds.stream()
                .map(groupMap::get)
                .filter(g -> g != null)
                .map(g -> {
                    long count = countMembers(g.getId());
                    return GroupSummaryVO.builder()
                            .id(g.getId())
                            .name(g.getName())
                            .avatarUrl(g.getAvatarUrl())
                            .description(g.getDescription())
                            .ownerId(g.getOwnerId())
                            .myRole(roleMap.get(g.getId()))
                            .memberCount(count)
                            .maxMembers(g.getMaxMembers())
                            .createdAt(g.getCreatedAt())
                            .build();
                })
                .toList();
    }

    public InvitePreviewVO createInvite(Long userId, Long groupId, InviteCreateRequest req) {
        assertMember(userId, groupId);
        GroupInfo group = getActiveGroup(groupId);

        int expireHours = req.getExpireHours() != null ? req.getExpireHours() : 168;
        int maxUses = req.getMaxUses() != null ? req.getMaxUses() : 20;

        GroupInvite invite = new GroupInvite();
        invite.setGroupId(groupId);
        invite.setInviterId(userId);
        invite.setInviteCode(generateUniqueCode());
        invite.setExpireAt(LocalDateTime.now().plusHours(expireHours));
        invite.setMaxUses(maxUses);
        invite.setUsedCount(0);
        invite.setStatus(1);
        groupInviteMapper.insert(invite);

        return toInvitePreview(invite, group, true);
    }

    public InvitePreviewVO previewInvite(String inviteCode) {
        GroupInvite invite = groupInviteMapper.selectOne(new LambdaQueryWrapper<GroupInvite>()
                .eq(GroupInvite::getInviteCode, inviteCode.trim().toUpperCase()));
        if (invite == null) {
            throw new BizException(ResultCode.INVITE_INVALID);
        }
        GroupInfo group = groupInfoMapper.selectById(invite.getGroupId());
        if (group == null || (group.getStatus() != null && group.getStatus() == 0)) {
            throw new BizException(ResultCode.INVITE_INVALID);
        }
        boolean valid = isInviteUsable(invite);
        return toInvitePreview(invite, group, valid);
    }

    @Transactional(rollbackFor = Exception.class)
    public GroupSummaryVO joinByInvite(Long userId, String inviteCode) {
        GroupInvite invite = groupInviteMapper.selectOne(new LambdaQueryWrapper<GroupInvite>()
                .eq(GroupInvite::getInviteCode, inviteCode.trim().toUpperCase()));
        if (invite == null || !isInviteUsable(invite)) {
            throw new BizException(ResultCode.INVITE_INVALID);
        }
        GroupInfo group = getActiveGroup(invite.getGroupId());

        GroupMember existing = groupMemberMapper.selectOne(new LambdaQueryWrapper<GroupMember>()
                .eq(GroupMember::getGroupId, group.getId())
                .eq(GroupMember::getUserId, userId));
        if (existing != null) {
            return GroupSummaryVO.builder()
                    .id(group.getId())
                    .name(group.getName())
                    .avatarUrl(group.getAvatarUrl())
                    .description(group.getDescription())
                    .ownerId(group.getOwnerId())
                    .myRole(existing.getRole())
                    .memberCount(countMembers(group.getId()))
                    .maxMembers(group.getMaxMembers())
                    .createdAt(group.getCreatedAt())
                    .build();
        }

        long currentCount = countMembers(group.getId());
        if (group.getMaxMembers() != null && currentCount >= group.getMaxMembers()) {
            throw new BizException(ResultCode.CONFLICT, "该群组人数已达上限");
        }

        GroupMember member = new GroupMember();
        member.setGroupId(group.getId());
        member.setUserId(userId);
        member.setRole(DiaryConstants.ROLE_MEMBER);
        member.setJoinedAt(LocalDateTime.now());
        groupMemberMapper.insert(member);

        invite.setUsedCount((invite.getUsedCount() == null ? 0 : invite.getUsedCount()) + 1);
        groupInviteMapper.updateById(invite);

        return GroupSummaryVO.builder()
                .id(group.getId())
                .name(group.getName())
                .avatarUrl(group.getAvatarUrl())
                .description(group.getDescription())
                .ownerId(group.getOwnerId())
                .myRole(DiaryConstants.ROLE_MEMBER)
                .memberCount(currentCount + 1)
                .maxMembers(group.getMaxMembers())
                .createdAt(group.getCreatedAt())
                .build();
    }

    public boolean isMember(Long userId, Long groupId) {
        Long count = groupMemberMapper.selectCount(new LambdaQueryWrapper<GroupMember>()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId));
        return count != null && count > 0;
    }

    public void assertMember(Long userId, Long groupId) {
        if (!isMember(userId, groupId)) {
            throw new BizException(ResultCode.FORBIDDEN, "你不是该群组成员");
        }
    }

    public Set<Long> getUserGroupIds(Long userId) {
        return groupMemberMapper.selectList(new LambdaQueryWrapper<GroupMember>()
                        .select(GroupMember::getGroupId)
                        .eq(GroupMember::getUserId, userId))
                .stream()
                .map(GroupMember::getGroupId)
                .collect(Collectors.toSet());
    }

    private GroupInfo getActiveGroup(Long groupId) {
        GroupInfo group = groupInfoMapper.selectById(groupId);
        if (group == null || (group.getStatus() != null && group.getStatus() == 0)) {
            throw new BizException(ResultCode.NOT_FOUND, "群组不存在或已解散");
        }
        return group;
    }

    private long countMembers(Long groupId) {
        Long count = groupMemberMapper.selectCount(new LambdaQueryWrapper<GroupMember>()
                .eq(GroupMember::getGroupId, groupId));
        return count != null ? count : 0L;
    }

    private boolean isInviteUsable(GroupInvite invite) {
        if (invite.getStatus() == null || invite.getStatus() != 1) {
            return false;
        }
        if (invite.getExpireAt() != null && invite.getExpireAt().isBefore(LocalDateTime.now())) {
            return false;
        }
        if (invite.getMaxUses() != null && invite.getMaxUses() > 0) {
            int used = invite.getUsedCount() == null ? 0 : invite.getUsedCount();
            return used < invite.getMaxUses();
        }
        return true;
    }

    private String generateUniqueCode() {
        for (int i = 0; i < 5; i++) {
            String candidate = RandomUtil.randomString(INVITE_CHARSET, 10);
            Long exists = groupInviteMapper.selectCount(new LambdaQueryWrapper<GroupInvite>()
                    .eq(GroupInvite::getInviteCode, candidate));
            if (exists == null || exists == 0) {
                return candidate;
            }
        }
        throw new BizException(ResultCode.SYSTEM_ERROR, "生成邀请码失败，请重试");
    }

    private InvitePreviewVO toInvitePreview(GroupInvite invite, GroupInfo group, boolean valid) {
        return InvitePreviewVO.builder()
                .inviteCode(invite.getInviteCode())
                .groupId(group.getId())
                .groupName(group.getName())
                .groupAvatarUrl(group.getAvatarUrl())
                .groupDescription(group.getDescription())
                .memberCount(countMembers(group.getId()))
                .maxMembers(group.getMaxMembers())
                .valid(valid)
                .expireAt(invite.getExpireAt())
                .build();
    }
}
