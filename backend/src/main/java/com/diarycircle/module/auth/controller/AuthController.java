package com.diarycircle.module.auth.controller;

import com.diarycircle.common.api.R;
import com.diarycircle.module.auth.dto.LoginResponse;
import com.diarycircle.module.auth.dto.WxLoginRequest;
import com.diarycircle.module.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "登录认证")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "微信小程序登录 (wx.login code)")
    @PostMapping("/wx-login")
    public R<LoginResponse> wxLogin(@Valid @RequestBody WxLoginRequest request) {
        return R.ok(authService.wxLogin(request.getCode()));
    }

    @Operation(summary = "本地开发快捷登录（仅 dev 环境可用）")
    @PostMapping("/dev-login")
    public R<LoginResponse> devLogin(@RequestParam(required = false) String openid) {
        return R.ok(authService.devLogin(openid));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok();
    }
}
