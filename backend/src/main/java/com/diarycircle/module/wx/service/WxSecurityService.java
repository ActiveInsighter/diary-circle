package com.diarycircle.module.wx.service;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import com.diarycircle.common.api.ResultCode;
import com.diarycircle.common.exception.BizException;
import com.diarycircle.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class WxSecurityService {

    private final ObjectProvider<WxMaService> wxMaServiceProvider;
    private final AppProperties appProperties;

    /**
     * WeChat text content security check (msgSecCheck v2).
     *
     * @param openid  user openid
     * @param content text to check
     * @param scene   1:profile, 2:comment, 3:forum, 4:social diary
     */
    public void assertTextSafe(String openid, String content, int scene) {
        if (!appProperties.getWx().isContentSecurityEnabled() || !StringUtils.hasText(content)) {
            return;
        }
        WxMaService wxMaService = wxMaServiceProvider.getIfAvailable();
        if (wxMaService == null) {
            log.warn("WxMaService is unavailable while contentSecurityEnabled=true");
            return;
        }
        try {
            WxMaMsgSecCheckCheckRequest request = WxMaMsgSecCheckCheckRequest.builder()
                    .openid(openid)
                    .scene(scene)
                    .version("2")
                    .content(content)
                    .build();
            WxMaMsgSecCheckCheckResponse response = wxMaService.getSecurityService().checkMessage(request);
            if (response != null && response.getResult() != null
                    && !"pass".equalsIgnoreCase(response.getResult().getSuggest())) {
                throw new BizException(ResultCode.CONTENT_RISK);
            }
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("WeChat msgSecCheck failed", ex);
            throw new BizException(ResultCode.SYSTEM_ERROR, "内容安全检测服务异常，请稍后重试");
        }
    }
}
