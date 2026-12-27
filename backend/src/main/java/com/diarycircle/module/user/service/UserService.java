package com.diarycircle.module.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.diarycircle.common.api.ResultCode;
import com.diarycircle.common.exception.BizException;
import com.diarycircle.module.user.dto.UserProfileUpdateRequest;
import com.diarycircle.module.user.dto.UserProfileVO;
import com.diarycircle.module.user.entity.User;
import com.diarycircle.module.user.mapper.UserMapper;
import com.diarycircle.module.wx.service.WxSecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final WxSecurityService wxSecurityService;

    public User getRequiredById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    public User findOrCreateByOpenid(String openid, String unionid) {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid));
        if (existing != null) {
            if (StringUtils.hasText(unionid) && !unionid.equals(existing.getUnionid())) {
                existing.setUnionid(unionid);
                userMapper.updateById(existing);
            }
            return existing;
        }
        User user = new User();
        user.setOpenid(openid);
        user.setUnionid(unionid);
        user.setNickname("日记新朋友");
        user.setStatus(1);
        userMapper.insert(user);
        return user;
    }

    public UserProfileVO updateProfile(Long userId, UserProfileUpdateRequest req) {
        User user = getRequiredById(userId);
        if (StringUtils.hasText(req.getNickname())) {
            wxSecurityService.assertTextSafe(user.getOpenid(), req.getNickname(), 1);
            user.setNickname(req.getNickname().trim());
        }
        if (req.getAvatarUrl() != null) {
            user.setAvatarUrl(req.getAvatarUrl().trim());
        }
        if (req.getBio() != null) {
            wxSecurityService.assertTextSafe(user.getOpenid(), req.getBio(), 1);
            user.setBio(req.getBio().trim());
        }
        userMapper.updateById(user);
        return UserProfileVO.from(user);
    }
}
