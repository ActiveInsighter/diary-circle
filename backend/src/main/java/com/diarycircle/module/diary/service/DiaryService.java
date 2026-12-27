package com.diarycircle.module.diary.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.diarycircle.common.api.PageResult;
import com.diarycircle.common.api.ResultCode;
import com.diarycircle.common.constant.DiaryConstants;
import com.diarycircle.common.exception.BizException;
import com.diarycircle.module.diary.dto.DiaryCreateRequest;
import com.diarycircle.module.diary.dto.DiaryVO;
import com.diarycircle.module.diary.entity.Diary;
import com.diarycircle.module.diary.entity.DiaryGroupRel;
import com.diarycircle.module.diary.mapper.DiaryGroupRelMapper;
import com.diarycircle.module.diary.mapper.DiaryMapper;
import com.diarycircle.module.group.service.GroupService;
import com.diarycircle.module.user.entity.User;
import com.diarycircle.module.user.mapper.UserMapper;
import com.diarycircle.module.user.service.UserService;
import com.diarycircle.module.wx.service.WxSecurityService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiaryService {

    private final DiaryMapper diaryMapper;
    private final DiaryGroupRelMapper diaryGroupRelMapper;
    private final GroupService groupService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final WxSecurityService wxSecurityService;
    private final ObjectMapper objectMapper;

    @Transactional(rollbackFor = Exception.class)
    public DiaryVO createDiary(Long userId, DiaryCreateRequest req) {
        User author = userService.getRequiredById(userId);
        wxSecurityService.assertTextSafe(author.getOpenid(), req.getTitle(), 4);
        wxSecurityService.assertTextSafe(author.getOpenid(), req.getContent(), 4);

        boolean shareToGroups = DiaryConstants.VISIBILITY_GROUP.equalsIgnoreCase(req.getVisibility())
                && !CollectionUtils.isEmpty(req.getGroupIds());
        List<Long> targetGroupIds = shareToGroups
                ? req.getGroupIds().stream().distinct().toList()
                : Collections.emptyList();

        if (shareToGroups) {
            for (Long groupId : targetGroupIds) {
                groupService.assertMember(userId, groupId);
            }
        }

        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setTitle(StringUtils.hasText(req.getTitle()) ? req.getTitle().trim() : null);
        diary.setContent(req.getContent().trim());
        diary.setMediaJson(toJson(req.getMediaKeys()));
        diary.setMood(req.getMood());
        diary.setWeather(req.getWeather());
        diary.setTagsJson(toJson(req.getTags()));
        diary.setLocation(req.getLocation());
        diary.setDiaryDate(req.getDiaryDate() != null ? req.getDiaryDate() : LocalDate.now());
        diary.setVisibility(shareToGroups ? DiaryConstants.VISIBILITY_GROUP : DiaryConstants.VISIBILITY_PRIVATE);
        diary.setAuditStatus(DiaryConstants.AUDIT_PASS);
        diaryMapper.insert(diary);

        LocalDateTime now = LocalDateTime.now();
        for (Long groupId : targetGroupIds) {
            DiaryGroupRel rel = new DiaryGroupRel();
            rel.setDiaryId(diary.getId());
            rel.setGroupId(groupId);
            rel.setCreatedAt(now);
            diaryGroupRelMapper.insert(rel);
        }

        return toVO(diary, author, targetGroupIds);
    }

    public PageResult<DiaryVO> listMyDiaries(Long userId, long page, long size) {
        Page<Diary> pageReq = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 50));
        Page<Diary> result = diaryMapper.selectPage(pageReq, new LambdaQueryWrapper<Diary>()
                .eq(Diary::getUserId, userId)
                .orderByDesc(Diary::getDiaryDate)
                .orderByDesc(Diary::getId));

        User author = userService.getRequiredById(userId);
        Map<Long, List<Long>> relMap = loadGroupIdsByDiaryIds(result.getRecords());
        List<DiaryVO> items = result.getRecords().stream()
                .map(d -> toVO(d, author, relMap.getOrDefault(d.getId(), Collections.emptyList())))
                .toList();
        return PageResult.of(items, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public PageResult<DiaryVO> listGroupDiaries(Long userId, Long groupId, long page, long size) {
        groupService.assertMember(userId, groupId);

        Page<DiaryGroupRel> relPageReq = new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 50));
        Page<DiaryGroupRel> relPage = diaryGroupRelMapper.selectPage(relPageReq, new LambdaQueryWrapper<DiaryGroupRel>()
                .eq(DiaryGroupRel::getGroupId, groupId)
                .orderByDesc(DiaryGroupRel::getCreatedAt)
                .orderByDesc(DiaryGroupRel::getId));

        if (relPage.getRecords().isEmpty()) {
            return PageResult.of(Collections.emptyList(), 0, relPage.getCurrent(), relPage.getSize());
        }

        List<Long> diaryIds = relPage.getRecords().stream().map(DiaryGroupRel::getDiaryId).toList();
        List<Diary> diaries = diaryMapper.selectByIds(diaryIds);
        Map<Long, Diary> diaryMap = diaries.stream()
                .filter(d -> DiaryConstants.AUDIT_PASS.equals(d.getAuditStatus()) || userId.equals(d.getUserId()))
                .collect(Collectors.toMap(Diary::getId, d -> d));

        Set<Long> authorIds = diaryMap.values().stream().map(Diary::getUserId).collect(Collectors.toSet());
        Map<Long, User> authorMap = authorIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectByIds(authorIds).stream().collect(Collectors.toMap(User::getId, u -> u));

        List<DiaryVO> items = diaryIds.stream()
                .map(diaryMap::get)
                .filter(d -> d != null)
                .map(d -> toVO(d, authorMap.get(d.getUserId()), List.of(groupId)))
                .toList();
        return PageResult.of(items, relPage.getTotal(), relPage.getCurrent(), relPage.getSize());
    }

    public DiaryVO getDetail(Long userId, Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) {
            throw new BizException(ResultCode.NOT_FOUND, "日记不存在");
        }
        List<Long> groupIds = diaryGroupRelMapper.selectList(new LambdaQueryWrapper<DiaryGroupRel>()
                        .eq(DiaryGroupRel::getDiaryId, diaryId))
                .stream()
                .map(DiaryGroupRel::getGroupId)
                .toList();

        if (!userId.equals(diary.getUserId())) {
            Set<Long> myGroups = groupService.getUserGroupIds(userId);
            boolean hasAccess = DiaryConstants.AUDIT_PASS.equals(diary.getAuditStatus())
                    && groupIds.stream().anyMatch(myGroups::contains);
            if (!hasAccess) {
                throw new BizException(ResultCode.FORBIDDEN, "无权查看该日记");
            }
        }

        User author = userMapper.selectById(diary.getUserId());
        return toVO(diary, author, groupIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDiary(Long userId, Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) {
            return;
        }
        if (!userId.equals(diary.getUserId())) {
            throw new BizException(ResultCode.FORBIDDEN, "仅作者可删除日记");
        }
        diaryMapper.deleteById(diaryId);
        diaryGroupRelMapper.delete(new LambdaQueryWrapper<DiaryGroupRel>()
                .eq(DiaryGroupRel::getDiaryId, diaryId));
    }

    private Map<Long, List<Long>> loadGroupIdsByDiaryIds(List<Diary> diaries) {
        if (diaries.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> ids = diaries.stream().map(Diary::getId).toList();
        return diaryGroupRelMapper.selectList(new LambdaQueryWrapper<DiaryGroupRel>()
                        .in(DiaryGroupRel::getDiaryId, ids))
                .stream()
                .collect(Collectors.groupingBy(
                        DiaryGroupRel::getDiaryId,
                        Collectors.mapping(DiaryGroupRel::getGroupId, Collectors.toList())
                ));
    }

    private DiaryVO toVO(Diary diary, User author, List<Long> groupIds) {
        return DiaryVO.builder()
                .id(diary.getId())
                .userId(diary.getUserId())
                .authorNickname(author != null ? author.getNickname() : "未知用户")
                .authorAvatarUrl(author != null ? author.getAvatarUrl() : null)
                .title(diary.getTitle())
                .content(diary.getContent())
                .mediaKeys(fromJsonList(diary.getMediaJson()))
                .mood(diary.getMood())
                .weather(diary.getWeather())
                .tags(fromJsonList(diary.getTagsJson()))
                .location(diary.getLocation())
                .diaryDate(diary.getDiaryDate())
                .visibility(diary.getVisibility())
                .auditStatus(diary.getAuditStatus())
                .groupIds(groupIds)
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .build();
    }

    private String toJson(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize list to json", ex);
            return null;
        }
    }

    private List<String> fromJsonList(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse json list: {}", json, ex);
            return Collections.emptyList();
        }
    }
}
