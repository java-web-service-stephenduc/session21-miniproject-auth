package com.re.ss21.miniproject.models.services;

import com.re.ss21.miniproject.models.dtos.req.LoginReq;
import com.re.ss21.miniproject.models.dtos.req.RegisterReq;
import com.re.ss21.miniproject.models.dtos.req.TokenRefreshRequest;
import com.re.ss21.miniproject.models.dtos.res.JwtRes;
import com.re.ss21.miniproject.models.dtos.res.TokenRefreshResponse;

public interface IAuthService {
    void register(RegisterReq req);

    JwtRes login(LoginReq req);

    TokenRefreshResponse refreshToken(TokenRefreshRequest request);

    void logout();
}
