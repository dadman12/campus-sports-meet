package com.sports.meet.backend.controller;
import static com.sports.meet.backend.config.AccessConfig.*;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.dto.LoginRequest;
import com.sports.meet.backend.dto.RegisterRequest;
import com.sports.meet.backend.entity.User;
import com.sports.meet.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 提供用户登录、注册、退出等认证功能
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class AuthController {
    @Autowired private org.springframework.security.oauth2.jwt.JwtEncoder encoder;

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<User> login(@RequestBody LoginRequest loginRequest) {
        User user = userService.login(loginRequest);
        if (user != null) {
            // 不返回密码
            user.setToken(issue(encoder, user));
            return ApiResponse.success("登录成功", user);
        } else {
            return ApiResponse.error(401, "用户名或密码错误");
        }
    }

    /**
     * 用户退出
     */
    @PostMapping("/logout")
    public ApiResponse<String> logout() {
        return ApiResponse.success("退出成功", "logout success");
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ApiResponse<User> register(@RequestBody RegisterRequest registerRequest) {
        try {
            User newUser = userService.register(registerRequest);
            // 不返回密码
            newUser.setPassword(null);
            return ApiResponse.success("注册成功", newUser);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(500, "注册失败，请稍后重试");
        }
    }
}