package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.entity.House;
import com.property.entity.User;
import com.property.entity.Visitor;
import com.property.service.HouseService;
import com.property.service.UserService;
import com.property.service.VisitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 访客登记控制器
 */
@RestController
@RequestMapping("/api/visitor")
@Tag(name = "访客登记")
public class VisitorController {

    @Autowired
    private VisitorService visitorService;

    @Autowired
    private HouseService houseService;

    @Autowired
    private UserService userService;

    /**
     * 填充被访人姓名
     */
    private void fillVisitorNames(List<Visitor> visitors) {
        if (visitors == null || visitors.isEmpty()) return;
        Set<Long> userIds = new HashSet<>();
        for (Visitor v : visitors) {
            if (v.getVisitUserId() != null) userIds.add(v.getVisitUserId());
        }
        if (userIds.isEmpty()) return;
        Map<Long, String> nameMap = new HashMap<>();
        userService.listByIds(userIds).forEach(u -> nameMap.put(u.getId(), u.getRealName()));
        for (Visitor v : visitors) {
            v.setVisitUserName(nameMap.getOrDefault(v.getVisitUserId(), ""));
        }
    }

    /**
     * 获取当前登录用户
     */
    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 分页查询访客列表
     */
    @GetMapping("/list")
    @Operation(summary ="分页查询访客列表")
    public Result<Page<Visitor>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String visitorName,
            @RequestParam(required = false) Integer status) {
        
        Page<Visitor> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Visitor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(visitorName), Visitor::getVisitorName, visitorName)
                .eq(status != null, Visitor::getStatus, status)
                .orderByDesc(Visitor::getCreateTime);
        
        Page<Visitor> result = visitorService.page(page, queryWrapper);
        fillVisitorNames(result.getRecords());
        return Result.success(result);
    }

    /**
     * 根据ID查询访客
     */
    @GetMapping("/{id}")
    @Operation(summary ="根据ID查询访客")
    public Result<Visitor> getById(@PathVariable Long id) {
        Visitor visitor = visitorService.getById(id);
        return Result.success(visitor);
    }

    /**
     * 预约访客
     */
    @PostMapping("/reserve")
    @Operation(summary ="预约访客")
    public Result<Visitor> reserve(@RequestBody Visitor visitor) {
        User currentUser = getCurrentUser();
        
        visitor.setVisitUserId(currentUser.getId());
        visitor.setStatus(0); // 已预约
        
        visitorService.save(visitor);
        return Result.success(visitor);
    }

    /**
     * 访客签到
     */
    @PostMapping("/checkin")
    @Operation(summary ="访客签到")
    public Result<Visitor> checkin(@RequestBody Visitor visitor) {
        User currentUser = getCurrentUser();
        
        visitor.setVisitUserId(currentUser.getId());
        visitor.setStatus(1); // 已到访
        visitor.setVisitTime(LocalDateTime.now());
        
        visitorService.save(visitor);
        return Result.success(visitor);
    }

    /**
     * 访客签退
     */
    @PutMapping("/{id}/checkout")
    @Operation(summary ="访客签退")
    public Result<Visitor> checkout(@PathVariable Long id) {
        Visitor visitor = visitorService.getById(id);
        if (visitor == null) {
            return Result.error("访客记录不存在");
        }
        
        visitor.setStatus(2); // 已离开
        visitor.setLeaveTime(LocalDateTime.now());
        
        visitorService.updateById(visitor);
        return Result.success(visitor);
    }

    /**
     * 取消预约
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary ="取消预约")
    public Result<Visitor> cancel(@PathVariable Long id) {
        Visitor visitor = visitorService.getById(id);
        if (visitor == null) {
            return Result.error("访客记录不存在");
        }
        
        visitor.setStatus(3); // 已取消
        visitorService.updateById(visitor);
        
        return Result.success(visitor);
    }

    /**
     * 获取来访我的房屋的访客列表（业主用）
     */
    @GetMapping("/my-house")
    @Operation(summary = "获取来访我房屋的访客")
    public Result<Page<Visitor>> myHouseVisitors(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        User currentUser = getCurrentUser();

        // 查询当前用户名下的所有房屋
        List<Long> houseIds = houseService.lambdaQuery()
                .eq(House::getOwnerId, currentUser.getId())
                .list()
                .stream()
                .map(House::getId)
                .collect(Collectors.toList());

        if (houseIds.isEmpty()) {
            return Result.success(new Page<>(pageNum, pageSize));
        }

        Page<Visitor> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Visitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Visitor::getHouseId, houseIds)
                .eq(status != null, Visitor::getStatus, status)
                .orderByDesc(Visitor::getCreateTime);

        Page<Visitor> result = visitorService.page(page, wrapper);
        fillVisitorNames(result.getRecords());
        return Result.success(result);
    }

    /**
     * 业主审批通过访客
     */
    @PutMapping("/{id}/approve")
    @Operation(summary = "审批通过访客")
    public Result<Visitor> approve(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Visitor visitor = visitorService.getById(id);
        if (visitor == null) {
            return Result.error("访客记录不存在");
        }

        // 验证房屋归属
        House house = houseService.getById(visitor.getHouseId());
        if (house == null || !currentUser.getId().equals(house.getOwnerId())) {
            return Result.error("无权审批此访客");
        }

        visitor.setApproveStatus(1); // 已批准
        visitorService.updateById(visitor);
        return Result.success(visitor);
    }

    /**
     * 业主拒绝访客
     */
    @PutMapping("/{id}/reject")
    @Operation(summary = "拒绝访客")
    public Result<Visitor> reject(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Visitor visitor = visitorService.getById(id);
        if (visitor == null) {
            return Result.error("访客记录不存在");
        }

        // 验证房屋归属
        House house = houseService.getById(visitor.getHouseId());
        if (house == null || !currentUser.getId().equals(house.getOwnerId())) {
            return Result.error("无权审批此访客");
        }

        visitor.setApproveStatus(2); // 已拒绝
        visitorService.updateById(visitor);
        return Result.success(visitor);
    }
}
