package com.diarycircle.module.auth.service;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.diarycircle.common.api.ResultCode;
import com.diarycircle.common.exception.BizException;
import com.diarycircle.config.AppProperties;
import com.diarycircle.module.auth.dto.LoginResponse;
import com.diarycircle.module.user.dto.UserProfileVO;
import com.diarycircle.module.user.entity.User;
import com.diarycircle.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final ObjectProvider<WxMaService> wxMaServiceProvider;
    private final UserService userService;
    private final AppProperties appProperties;

    public LoginResponse wxLogin(String code) {
        WxMaService wxMaService = wxMaServiceProvider.getIfAvailable();
        if (wxMaService == null) {
            throw new BizException(ResultCode.SYSTEM_ERROR, "微信小程序配置未就绪");
        }
        try {
            WxMaJscode2SessionResult session = wxMaService.getUserService().getSessionInfo(code);
            if (!StringUtils.hasText(session.getOpenid())) {
                throw new BizException(ResultCode.UNAUTHORIZED, "微信登录凭证无效");
            }
            User user = userService.findOrCreateByOpenid(session.getOpenid(), session.getUnionid());
            return buildLoginResponse(user);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("WeChat code2session failed", ex);
            throw new BizException(ResultCode.UNAUTHORIZED, "微信登录失败，请重试");
        }
    }

    public LoginResponse devLogin(String mockOpenid) {
        if (!appProperties.getAuth().isDevLoginEnabled()) {
            throw new BizException(ResultCode.FORBIDDEN, "当前环境未开启开发快捷登录");
        }
        String openid = StringUtils.hasText(mockOpenid) ? mockOpenid.trim() : "dev_openid_001";
        User user = userService.findOrCreateByOpenid(openid, null);
        return buildLoginResponse(user);
    }

    public void logout() {
        StpUtil.logout();
    }

    private LoginResponse buildLoginResponse(User user) {
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        StpUtil.login(user.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        return LoginResponse.builder()
                .tokenName(tokenInfo.getTokenName())
                .tokenPrefix("Bearer")
                .tokenValue(tokenInfo.getTokenValue())
                .user(UserProfileVO.from(user))
                .build();
    }
}
