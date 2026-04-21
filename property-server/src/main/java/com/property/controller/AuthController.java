package com.property.controller;

import com.property.common.Result;
import com.property.dto.LoginDTO;
import com.property.dto.PasswordDTO;
import com.property.dto.UserDTO;
import com.property.entity.User;
import com.property.service.UserService;
import com.property.security.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证管理控制器
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 获取当前登录用户
     */
    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary ="用户登录")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        // 根据用户名查询用户
        User user = userService.lambdaQuery()
                .eq(User::getUsername, loginDTO.getUsername())
                .one();
        
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        
        // 生成token
        String token = jwtUtils.generateToken(user.getUsername());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        
        return Result.success(data);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @Operation(summary ="用户注册")
    public Result<User> register(@RequestBody UserDTO userDTO) {
        // 检查用户名是否已存在
        long count = userService.lambdaQuery()
                .eq(User::getUsername, userDTO.getUsername())
                .count();
        if (count > 0) {
            return Result.error("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (userDTO.getPhone() != null) {
            long phoneCount = userService.lambdaQuery()
                    .eq(User::getPhone, userDTO.getPhone())
                    .count();
            if (phoneCount > 0) {
                return Result.error("手机号已被注册");
            }
        }
        
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        // 设置默认角色为业主
        user.setRoleId(3L);
        // 加密密码
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        // 设置默认状态
        user.setStatus(1);
        
        userService.save(user);
        user.setPassword(null);
        
        return Result.success(user);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @Operation(summary ="获取当前用户信息")
    public Result<User> info() {
        User currentUser = getCurrentUser();
        User user = userService.getById(currentUser.getId());
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @Operation(summary ="修改密码")
    public Result<Void> changePassword(@RequestBody PasswordDTO passwordDTO) {
        User currentUser = getCurrentUser();
        User user = userService.getById(currentUser.getId());
        
        // 验证旧密码
        if (!passwordEncoder.matches(passwordDTO.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
        userService.updateById(user);
        
        return Result.success();
    }
}
