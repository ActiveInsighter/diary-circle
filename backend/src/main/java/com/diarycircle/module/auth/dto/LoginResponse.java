package com.diarycircle.module.auth.dto;

import com.diarycircle.module.user.dto.UserProfileVO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String tokenName;
    private String tokenPrefix;
    private String tokenValue;
    private UserProfileVO user;
}
