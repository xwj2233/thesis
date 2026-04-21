package com.property.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.dto.ComplaintDTO;
import com.property.dto.ComplaintHandleDTO;
import com.property.dto.ComplaintRatingDTO;
import com.property.entity.Complaint;
import com.property.entity.User;
import com.property.service.ComplaintService;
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
@RequestMapping("/api/complaint")
@Tag(name = "投诉建议")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    private void fillComplaintNames(List<Complaint> complaints) {
        if (complaints == null || complaints.isEmpty()) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        for (Complaint complaint : complaints) {
            if (complaint.getUserId() != null) {
                userIds.add(complaint.getUserId());
            }
            if (complaint.getHandlerId() != null) {
                userIds.add(complaint.getHandlerId());
            }
        }
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = new HashMap<>();
        userService.listByIds(userIds).forEach(user -> nameMap.put(user.getId(), user.getRealName()));
        for (Complaint complaint : complaints) {
            complaint.setUserName(nameMap.getOrDefault(complaint.getUserId(), ""));
            complaint.setHandlerName(nameMap.getOrDefault(complaint.getHandlerId(), ""));
        }
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private String generateComplaintNo() {
        String dateStr = DateUtil.format(new Date(), "yyyyMMdd");
        long count = complaintService.lambdaQuery()
                .likeRight(Complaint::getComplaintNo, "TS" + dateStr)
                .count();
        return "TS" + dateStr + String.format("%04d", count + 1);
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询投诉列表")
    public Result<Page<Complaint>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {

        Page<Complaint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Complaint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(type != null, Complaint::getType, type)
                .eq(status != null, Complaint::getStatus, status)
                .eq(userId != null, Complaint::getUserId, userId)
                .orderByAsc(Complaint::getStatus)
                .orderByDesc(Complaint::getCreateTime);

        Page<Complaint> result = complaintService.page(page, queryWrapper);
        fillComplaintNames(result.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询投诉")
    public Result<Complaint> getById(@PathVariable Long id) {
        return Result.success(complaintService.getById(id));
    }

    @PostMapping
    @Operation(summary = "提交投诉建议")
    public Result<Complaint> create(@Valid @RequestBody ComplaintDTO complaintDTO) {
        User currentUser = getCurrentUser();
        Complaint complaint = new Complaint();
        BeanUtils.copyProperties(complaintDTO, complaint);
        complaint.setComplaintNo(generateComplaintNo());
        complaint.setUserId(currentUser.getId());
        complaint.setStatus(0);
        complaintService.save(complaint);
        return Result.success(complaint);
    }

    @PutMapping("/{id}/accept")
    @Operation(summary = "受理投诉")
    public Result<Complaint> accept(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Complaint complaint = complaintService.getById(id);
        if (complaint == null) {
            return Result.error("投诉记录不存在");
        }

        complaint.setStatus(1);
        complaint.setHandlerId(currentUser.getId());
        complaint.setHandleTime(LocalDateTime.now());
        complaintService.updateById(complaint);
        return Result.success(complaint);
    }

    @PutMapping("/{id}/handle")
    @Operation(summary = "处理投诉")
    public Result<Complaint> handle(@PathVariable Long id, @Valid @RequestBody ComplaintHandleDTO handleDTO) {
        Complaint complaint = complaintService.getById(id);
        if (complaint == null) {
            return Result.error("投诉记录不存在");
        }

        complaint.setHandleResult(handleDTO.getHandleResult());
        complaint.setStatus(2);
        complaint.setCompleteTime(LocalDateTime.now());
        complaintService.updateById(complaint);
        return Result.success(complaint);
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "关闭投诉")
    public Result<Complaint> close(@PathVariable Long id) {
        Complaint complaint = complaintService.getById(id);
        if (complaint == null) {
            return Result.error("投诉记录不存在");
        }

        complaint.setStatus(3);
        complaintService.updateById(complaint);
        return Result.success(complaint);
    }

    @PutMapping("/{id}/rating")
    @Operation(summary = "评价满意度")
    public Result<Complaint> rating(@PathVariable Long id, @Valid @RequestBody ComplaintRatingDTO ratingDTO) {
        Complaint complaint = complaintService.getById(id);
        if (complaint == null) {
            return Result.error("投诉记录不存在");
        }

        complaint.setRating(ratingDTO.getRating());
        complaint.setRatingComment(ratingDTO.getRatingComment());
        complaintService.updateById(complaint);
        return Result.success(complaint);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的投诉记录")
    public Result<Page<Complaint>> myComplaints(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        User currentUser = getCurrentUser();
        Page<Complaint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Complaint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Complaint::getUserId, currentUser.getId())
                .orderByAsc(Complaint::getStatus)
                .orderByDesc(Complaint::getCreateTime);

        Page<Complaint> result = complaintService.page(page, queryWrapper);
        fillComplaintNames(result.getRecords());
        return Result.success(result);
    }
}
