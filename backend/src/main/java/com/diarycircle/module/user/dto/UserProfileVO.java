package com.diarycircle.module.user.dto;

import com.diarycircle.module.user.entity.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileVO {

    private Long id;
    private String nickname;
    private String avatarUrl;
    private String bio;

    public static UserProfileVO from(User user) {
        return UserProfileVO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .build();
    }
}
