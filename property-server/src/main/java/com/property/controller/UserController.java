package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.entity.House;
import com.property.entity.User;
import com.property.service.HouseService;
import com.property.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private HouseService houseService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    @Operation(summary ="分页查询用户列表")
    public Result<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long buildingId) {
        
        Page<User> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(username), User::getUsername, username)
                .like(StringUtils.hasText(phone), User::getPhone, phone)
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreateTime);
        
        // 按楼栋筛选: 查找该楼栋下所有业主ID
        if (buildingId != null) {
            List<Long> ownerIds = houseService.lambdaQuery()
                    .eq(House::getBuildingId, buildingId)
                    .isNotNull(House::getOwnerId)
                    .list()
                    .stream()
                    .map(House::getOwnerId)
                    .distinct()
                    .collect(Collectors.toList());
            if (ownerIds.isEmpty()) {
                // 该楼栋无业主，返回空结果
                return Result.success(page);
            }
            queryWrapper.in(User::getId, ownerIds);
        }
        
        Page<User> result = userService.page(page, queryWrapper);
        // 清除密码
        result.getRecords().forEach(user -> user.setPassword(null));
        
        return Result.success(result);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    @Operation(summary ="根据ID查询用户")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    @Operation(summary ="新增用户")
    public Result<User> create(@RequestBody User user) {
        // 检查用户名是否已存在
        long count = userService.lambdaQuery()
                .eq(User::getUsername, user.getUsername())
                .count();
        if (count > 0) {
            return Result.error("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.save(user);
        user.setPassword(null);
        
        return Result.success(user);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @Operation(summary ="更新用户")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        // 不更新密码
        user.setPassword(null);
        userService.updateById(user);
        return Result.success(user);
    }

    /**
     * 删除用户(逻辑删除)
     */
    @DeleteMapping("/{id}")
    @Operation(summary ="删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }
}
