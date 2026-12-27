package com.diarycircle;

import com.diarycircle.common.api.R;
import com.diarycircle.common.api.ResultCode;
import com.diarycircle.common.constant.DiaryConstants;
import com.diarycircle.common.exception.BizException;
import com.diarycircle.module.diary.entity.Diary;
import com.diarycircle.module.diary.entity.DiaryGroupRel;
import com.diarycircle.module.diary.mapper.DiaryGroupRelMapper;
import com.diarycircle.module.diary.mapper.DiaryMapper;
import com.diarycircle.module.diary.service.DiaryService;
import com.diarycircle.module.group.service.GroupService;
import com.diarycircle.module.user.mapper.UserMapper;
import com.diarycircle.module.user.service.UserService;
import com.diarycircle.module.wx.service.WxSecurityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiaryServiceAuthorizationTests {

    @Mock
    private DiaryMapper diaryMapper;
    @Mock
    private DiaryGroupRelMapper diaryGroupRelMapper;
    @Mock
    private GroupService groupService;
    @Mock
    private UserService userService;
    @Mock
    private UserMapper userMapper;
    @Mock
    private WxSecurityService wxSecurityService;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private DiaryService diaryService;

    @Test
    void responseWrapperShouldExposeSuccessCode() {
        R<String> resp = R.ok("hello");
        assertThat(resp.getCode()).isEqualTo(ResultCode.SUCCESS.getCode());
        assertThat(resp.getData()).isEqualTo("hello");
    }

    @Test
    void privateDiaryShouldRejectNonAuthor() {
        Diary diary = new Diary();
        diary.setId(100L);
        diary.setUserId(1L);
        diary.setVisibility(DiaryConstants.VISIBILITY_PRIVATE);
        diary.setAuditStatus(DiaryConstants.AUDIT_PASS);

        when(diaryMapper.selectById(100L)).thenReturn(diary);
        when(diaryGroupRelMapper.selectList(any())).thenReturn(List.of());
        when(groupService.getUserGroupIds(2L)).thenReturn(Set.of(10L));

        assertThatThrownBy(() -> diaryService.getDetail(2L, 100L))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("无权查看");
    }

    @Test
    void groupDiaryShouldAllowSharedGroupMember() {
        Diary diary = new Diary();
        diary.setId(101L);
        diary.setUserId(1L);
        diary.setContent("Group diary content");
        diary.setVisibility(DiaryConstants.VISIBILITY_GROUP);
        diary.setAuditStatus(DiaryConstants.AUDIT_PASS);

        DiaryGroupRel rel = new DiaryGroupRel();
        rel.setDiaryId(101L);
        rel.setGroupId(10L);

        when(diaryMapper.selectById(101L)).thenReturn(diary);
        when(diaryGroupRelMapper.selectList(any())).thenReturn(List.of(rel));
        when(groupService.getUserGroupIds(2L)).thenReturn(Set.of(10L));
        when(userMapper.selectById(1L)).thenReturn(null);

        var vo = diaryService.getDetail(2L, 101L);
        assertThat(vo.getId()).isEqualTo(101L);
        assertThat(vo.getGroupIds()).containsExactly(10L);
    }
}
