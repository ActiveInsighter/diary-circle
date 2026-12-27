package com.diarycircle.module.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.diarycircle.common.api.R;
import com.diarycircle.module.user.dto.UserProfileUpdateRequest;
import com.diarycircle.module.user.dto.UserProfileVO;
import com.diarycircle.module.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "用户资料")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取当前用户资料")
    @GetMapping("/me")
    public R<UserProfileVO> me() {
        Long userId = StpUtil.getLoginIdAsLong();
        return R.ok(UserProfileVO.from(userService.getRequiredById(userId)));
    }

    @Operation(summary = "更新当前用户资料")
    @PutMapping("/me")
    public R<UserProfileVO> updateMe(@Valid @RequestBody UserProfileUpdateRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userService.updateProfile(userId, req));
    }
}
