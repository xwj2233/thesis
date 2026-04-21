package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.entity.Complaint;
import com.property.entity.FeeBill;
import com.property.entity.Notice;
import com.property.entity.Repair;
import com.property.service.ComplaintService;
import com.property.service.FeeBillService;
import com.property.service.NoticeService;
import com.property.service.RepairService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公共数据控制器（无需登录）
 */
@RestController
@RequestMapping("/api/public")
@Tag(name = "公共数据")
public class PublicController {

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private RepairService repairService;

    @Autowired
    private FeeBillService feeBillService;

    @Autowired
    private ComplaintService complaintService;

    /**
     * 获取已发布的公告列表
     */
    @GetMapping("/notices")
    @Operation(summary = "获取公开公告列表")
    public Result<Page<Notice>> publicNotices(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1) // 只返回已发布的
                .orderByDesc(Notice::getIsTop)
                .orderByDesc(Notice::getPublishTime);

        Page<Notice> result = noticeService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 获取最近报修摘要（匿名化）
     */
    @GetMapping("/repairs")
    @Operation(summary = "获取公开报修动态")
    public Result<List<PublicRepairVO>> publicRepairs(
            @RequestParam(defaultValue = "10") Integer limit) {

        LambdaQueryWrapper<Repair> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Repair::getStatus)
                .orderByDesc(Repair::getCreateTime)
                .last("LIMIT " + Math.min(limit, 20));

        List<Repair> repairs = repairService.list(wrapper);
        List<PublicRepairVO> voList = repairs.stream().map(r -> {
            PublicRepairVO vo = new PublicRepairVO();
            vo.setRepairNo(r.getRepairNo());
            vo.setType(r.getType());
            vo.setTitle(r.getTitle());
            vo.setStatus(r.getStatus());
            vo.setCreateTime(r.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    /**
     * 获取费用统计摘要
     */
    @GetMapping("/fee-summary")
    @Operation(summary = "获取公开费用概览")
    public Result<PublicFeeSummaryVO> publicFeeSummary() {
        List<FeeBill> allBills = feeBillService.list();

        PublicFeeSummaryVO vo = new PublicFeeSummaryVO();
        vo.setTotalBillCount(allBills.size());
        vo.setPaidCount((int) allBills.stream().filter(b -> b.getStatus() != null && b.getStatus() == 1).count());
        vo.setUnpaidCount((int) allBills.stream().filter(b -> b.getStatus() != null && b.getStatus() == 0).count());
        vo.setTotalAmount(allBills.stream()
                .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setPaidAmount(allBills.stream()
                .filter(b -> b.getStatus() != null && b.getStatus() == 1)
                .map(b -> b.getPaidAmount() != null ? b.getPaidAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return Result.success(vo);
    }

    /**
     * 获取最近投诉进展（匿名化）
     */
    @GetMapping("/complaints")
    @Operation(summary = "获取公开投诉进展")
    public Result<List<PublicComplaintVO>> publicComplaints(
            @RequestParam(defaultValue = "10") Integer limit) {

        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Complaint::getStatus)
                .orderByDesc(Complaint::getCreateTime)
                .last("LIMIT " + Math.min(limit, 20));

        List<Complaint> complaints = complaintService.list(wrapper);
        List<PublicComplaintVO> voList = complaints.stream().map(c -> {
            PublicComplaintVO vo = new PublicComplaintVO();
            vo.setComplaintNo(c.getComplaintNo());
            vo.setType(c.getType());
            vo.setTitle(c.getTitle());
            vo.setStatus(c.getStatus());
            vo.setHandleResult(c.getHandleResult());
            vo.setCreateTime(c.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    // ========== VO 内部类 ==========

    @Data
    public static class PublicRepairVO {
        private String repairNo;
        private Integer type;
        private String title;
        private Integer status;
        private LocalDateTime createTime;
    }

    @Data
    public static class PublicComplaintVO {
        private String complaintNo;
        private Integer type;
        private String title;
        private Integer status;
        private String handleResult;
        private LocalDateTime createTime;
    }

    @Data
    public static class PublicFeeSummaryVO {
        private Integer totalBillCount;
        private Integer paidCount;
        private Integer unpaidCount;
        private BigDecimal totalAmount;
        private BigDecimal paidAmount;
    }
}
