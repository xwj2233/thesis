package com.property.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.dto.RepairAssignDTO;
import com.property.dto.RepairCompleteDTO;
import com.property.dto.RepairDTO;
import com.property.dto.RepairRatingDTO;
import com.property.entity.Repair;
import com.property.entity.User;
import com.property.service.RepairService;
import com.property.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/repair")
@Tag(name = "报修管理")
public class RepairController {

    @Autowired
    private RepairService repairService;

    @Autowired
    private UserService userService;

    private void fillRepairNames(List<Repair> repairs) {
        if (repairs == null || repairs.isEmpty()) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        for (Repair repair : repairs) {
            if (repair.getUserId() != null) {
                userIds.add(repair.getUserId());
            }
            if (repair.getHandlerId() != null) {
                userIds.add(repair.getHandlerId());
            }
        }
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = new HashMap<>();
        userService.listByIds(userIds).forEach(user -> nameMap.put(user.getId(), user.getRealName()));
        for (Repair repair : repairs) {
            repair.setUserName(nameMap.getOrDefault(repair.getUserId(), ""));
            repair.setHandlerName(nameMap.getOrDefault(repair.getHandlerId(), ""));
        }
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private String generateRepairNo() {
        String dateStr = DateUtil.format(new Date(), "yyyyMMdd");
        long count = repairService.lambdaQuery()
                .likeRight(Repair::getRepairNo, "BX" + dateStr)
                .count();
        return "BX" + dateStr + String.format("%04d", count + 1);
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询报修列表")
    public Result<Page<Repair>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Long userId) {

        Page<Repair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Repair> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(status != null, Repair::getStatus, status)
                .eq(type != null, Repair::getType, type)
                .eq(userId != null, Repair::getUserId, userId)
                .orderByAsc(Repair::getStatus)
                .orderByDesc(Repair::getCreateTime);

        Page<Repair> result = repairService.page(page, queryWrapper);
        fillRepairNames(result.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询报修")
    public Result<Repair> getById(@PathVariable Long id) {
        return Result.success(repairService.getById(id));
    }

    @PostMapping
    @Operation(summary = "提交报修")
    public Result<Repair> create(@Valid @RequestBody RepairDTO repairDTO) {
        User currentUser = getCurrentUser();
        Repair repair = new Repair();
        BeanUtils.copyProperties(repairDTO, repair);
        repair.setRepairNo(generateRepairNo());
        repair.setUserId(currentUser.getId());
        repair.setStatus(0);
        repairService.save(repair);
        return Result.success(repair);
    }

    @PutMapping("/{id}/assign")
    @Operation(summary = "分配处理人")
    public Result<Repair> assign(@PathVariable Long id, @Valid @RequestBody RepairAssignDTO assignDTO) {
        Repair repair = repairService.getById(id);
        if (repair == null) {
            return Result.error("报修记录不存在");
        }

        repair.setHandlerId(assignDTO.getHandlerId());
        repair.setStatus(1);
        repair.setHandleTime(LocalDateTime.now());
        repairService.updateById(repair);
        return Result.success(repair);
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成报修")
    public Result<Repair> complete(@PathVariable Long id, @Valid @RequestBody RepairCompleteDTO completeDTO) {
        Repair repair = repairService.getById(id);
        if (repair == null) {
            return Result.error("报修记录不存在");
        }

        repair.setFeedback(completeDTO.getFeedback());
        repair.setStatus(2);
        repair.setCompleteTime(LocalDateTime.now());
        repairService.updateById(repair);
        return Result.success(repair);
    }

    @PutMapping("/{id}/rating")
    @Operation(summary = "评价报修")
    public Result<Repair> rating(@PathVariable Long id, @Valid @RequestBody RepairRatingDTO ratingDTO) {
        Repair repair = repairService.getById(id);
        if (repair == null) {
            return Result.error("报修记录不存在");
        }

        repair.setRating(ratingDTO.getRating());
        repair.setRatingComment(ratingDTO.getRatingComment());
        repairService.updateById(repair);
        return Result.success(repair);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消报修")
    public Result<Repair> cancel(@PathVariable Long id) {
        Repair repair = repairService.getById(id);
        if (repair == null) {
            return Result.error("报修记录不存在");
        }

        repair.setStatus(3);
        repairService.updateById(repair);
        return Result.success(repair);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的报修记录")
    public Result<Page<Repair>> myRepairs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        User currentUser = getCurrentUser();
        Page<Repair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Repair> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Repair::getUserId, currentUser.getId())
                .orderByAsc(Repair::getStatus)
                .orderByDesc(Repair::getCreateTime);

        Page<Repair> result = repairService.page(page, queryWrapper);
        fillRepairNames(result.getRecords());
        return Result.success(result);
    }
}
