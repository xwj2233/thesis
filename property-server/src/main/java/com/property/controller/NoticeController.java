package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.dto.NoticeStatusDTO;
import com.property.entity.Notice;
import com.property.entity.NoticeRead;
import com.property.entity.User;
import com.property.service.NoticeReadService;
import com.property.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/notice")
@Tag(name = "公告管理")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private NoticeReadService noticeReadService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询公告列表")
    public Result<Page<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {

        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(title), Notice::getTitle, title)
                .eq(type != null, Notice::getType, type)
                .eq(status != null, Notice::getStatus, status)
                .orderByDesc(Notice::getIsTop)
                .orderByDesc(Notice::getPublishTime);

        return Result.success(noticeService.page(page, queryWrapper));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询公告")
    public Result<Notice> getById(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice != null) {
            notice.setViewCount((notice.getViewCount() == null ? 0 : notice.getViewCount()) + 1);
            noticeService.updateById(notice);
        }
        return Result.success(notice);
    }

    @PostMapping
    @Operation(summary = "新增公告")
    public Result<Notice> create(@RequestBody Notice notice) {
        User currentUser = getCurrentUser();
        notice.setPublisherId(currentUser.getId());
        notice.setViewCount(0);
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }
        if (notice.getStatus() == null) {
            notice.setStatus(0);
        }
        noticeService.save(notice);
        return Result.success(notice);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新公告")
    public Result<Notice> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeService.updateById(notice);
        return Result.success(notice);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除公告")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "发布或取消发布公告")
    public Result<Notice> updateStatus(@PathVariable Long id, @Valid @RequestBody NoticeStatusDTO noticeStatusDTO) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }

        Integer status = noticeStatusDTO.getStatus();
        notice.setStatus(status);
        if (status == 1) {
            notice.setPublishTime(LocalDateTime.now());
        }

        noticeService.updateById(notice);
        return Result.success(notice);
    }

    @PutMapping("/{id}/top")
    @Operation(summary = "置顶或取消置顶公告")
    public Result<Notice> toggleTop(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }

        notice.setIsTop(notice.getIsTop() != null && notice.getIsTop() == 1 ? 0 : 1);
        noticeService.updateById(notice);
        return Result.success(notice);
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "标记公告已读")
    public Result<Void> markAsRead(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        long count = noticeReadService.lambdaQuery()
                .eq(NoticeRead::getNoticeId, id)
                .eq(NoticeRead::getUserId, currentUser.getId())
                .count();

        if (count == 0) {
            NoticeRead noticeRead = new NoticeRead();
            noticeRead.setNoticeId(id);
            noticeRead.setUserId(currentUser.getId());
            noticeRead.setReadTime(LocalDateTime.now());
            noticeReadService.save(noticeRead);
        }

        return Result.success();
    }

    @GetMapping("/unread/count")
    @Operation(summary = "获取未读公告数量")
    public Result<Long> getUnreadCount() {
        User currentUser = getCurrentUser();
        long totalCount = noticeService.lambdaQuery()
                .eq(Notice::getStatus, 1)
                .count();
        long readCount = noticeReadService.lambdaQuery()
                .eq(NoticeRead::getUserId, currentUser.getId())
                .count();

        return Result.success(Math.max(0, totalCount - readCount));
    }
}
