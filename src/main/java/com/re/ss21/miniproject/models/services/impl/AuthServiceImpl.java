package com.re.ss21.miniproject.models.services.impl;

import com.re.ss21.miniproject.exceptions.HttpBadRequestException;
import com.re.ss21.miniproject.exceptions.TokenRefreshException;
import com.re.ss21.miniproject.models.constants.RoleName;
import com.re.ss21.miniproject.models.dtos.req.LoginReq;
import com.re.ss21.miniproject.models.dtos.req.RegisterReq;
import com.re.ss21.miniproject.models.dtos.req.TokenRefreshRequest;
import com.re.ss21.miniproject.models.dtos.res.JwtRes;
import com.re.ss21.miniproject.models.dtos.res.TokenRefreshResponse;
import com.re.ss21.miniproject.models.entities.RefreshToken;
import com.re.ss21.miniproject.models.entities.Role;
import com.re.ss21.miniproject.models.entities.User;
import com.re.ss21.miniproject.models.repositories.IUserRepository;
import com.re.ss21.miniproject.models.services.IAuthService;
import com.re.ss21.miniproject.models.services.IRoleService;
import com.re.ss21.miniproject.models.services.RefreshTokenService;
import com.re.ss21.miniproject.security.jwt.JwtUtils;
import com.re.ss21.miniproject.security.principal.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {
    private final IRoleService roleService;
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    @Override
    public void register(RegisterReq req) {
        Set<Role> roles = new HashSet<>();
        roles.add(roleService.findByRoleName(RoleName.ROLE_USER));
        User user = User.builder()
                .fullName(req.getFullName())
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .roles(roles)
                .build();
        userRepository.save(user);
    }

    @Override
    public JwtRes login(LoginReq req) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        } catch (AuthenticationException e) {
            throw new HttpBadRequestException("Username or password is incorrect");
        }

        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUser().getId());

        return JwtRes.builder()
                .accessToken(jwtUtils.generateToken(userDetails.getUsername()))
                .refreshToken(refreshToken.getToken())
                .fullName(userDetails.getUser().getFullName())
                .roles(userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority).collect(Collectors.toSet()))
                .build();
    }

    @Override
    public TokenRefreshResponse refreshToken(TokenRefreshRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new TokenRefreshException("Refresh token not found"));

        refreshTokenService.verifyExpiration(refreshToken);

        String username = refreshToken.getUser().getUsername();
        String newAccessToken = jwtUtils.generateToken(username);

        return TokenRefreshResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .build();
    }

    @Override
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            refreshTokenService.revokeAllByUser(userDetails.getUser().getId());
        }
    }
}