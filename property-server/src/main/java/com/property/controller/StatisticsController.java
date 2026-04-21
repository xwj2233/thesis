package com.property.controller;

import com.property.common.Result;
import com.property.entity.*;
import com.property.service.*;
import com.property.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
@Tag(name = "数据统计")
public class StatisticsController {

    @Autowired
    private UserService userService;

    @Autowired
    private HouseService houseService;

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private RepairService repairService;

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private FeeBillService feeBillService;

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private VisitorService visitorService;

    /**
     * 获取仪表盘数据
     */
    @GetMapping("/dashboard")
    @Operation(summary ="获取仪表盘数据")
    public Result<DashboardVO> dashboard() {
        DashboardVO dashboardVO = new DashboardVO();
        
        // 用户总数
        dashboardVO.setUserCount(userService.count());
        
        // 楼栋总数
        dashboardVO.setBuildingCount(buildingService.count());
        
        // 房屋总数
        dashboardVO.setHouseCount(houseService.count());
        
        // 已入住房屋数
        long occupiedHouseCount = houseService.lambdaQuery()
                .eq(House::getStatus, 1)
                .count();
        dashboardVO.setOccupiedHouseCount(occupiedHouseCount);
        
        // 车位总数
        dashboardVO.setParkingCount(parkingService.count());
        
        // 待处理报修数
        long pendingRepairCount = repairService.lambdaQuery()
                .eq(Repair::getStatus, 0)
                .count();
        dashboardVO.setPendingRepairCount(pendingRepairCount);
        
        // 待处理投诉数
        long pendingComplaintCount = complaintService.lambdaQuery()
                .eq(Complaint::getStatus, 0)
                .count();
        dashboardVO.setPendingComplaintCount(pendingComplaintCount);
        
        // 今日访客数
        long todayVisitorCount = visitorService.lambdaQuery()
                .apply("DATE(visit_time) = CURDATE()")
                .count();
        dashboardVO.setTodayVisitorCount(todayVisitorCount);
        
        // 本月收费总额
        List<FeeBill> paidBills = feeBillService.lambdaQuery()
                .eq(FeeBill::getStatus, 1)
                .apply("DATE_FORMAT(pay_time, '%Y-%m') = DATE_FORMAT(NOW(), '%Y-%m')")
                .list();
        BigDecimal monthlyFeeAmount = paidBills.stream()
                .map(FeeBill::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboardVO.setMonthlyFeeAmount(monthlyFeeAmount);
        
        return Result.success(dashboardVO);
    }

    /**
     * 获取报修统计
     */
    @GetMapping("/repair")
    @Operation(summary ="获取报修统计")
    public Result<Map<String, Object>> repairStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        // 按类型统计
        List<Repair> allRepairs = repairService.list();
        Map<Integer, Long> countByType = allRepairs.stream()
                .collect(Collectors.groupingBy(Repair::getType, Collectors.counting()));
        result.put("countByType", countByType);
        
        // 按状态统计
        Map<Integer, Long> countByStatus = allRepairs.stream()
                .collect(Collectors.groupingBy(Repair::getStatus, Collectors.counting()));
        result.put("countByStatus", countByStatus);
        
        // 总数
        result.put("totalCount", allRepairs.size());
        
        // 待处理数
        long pendingCount = allRepairs.stream()
                .filter(r -> r.getStatus() == 0)
                .count();
        result.put("pendingCount", pendingCount);
        
        // 处理中数
        long processingCount = allRepairs.stream()
                .filter(r -> r.getStatus() == 1)
                .count();
        result.put("processingCount", processingCount);
        
        // 已完成数
        long completedCount = allRepairs.stream()
                .filter(r -> r.getStatus() == 2)
                .count();
        result.put("completedCount", completedCount);
        
        return Result.success(result);
    }

    /**
     * 获取费用统计
     */
    @GetMapping("/fee")
    @Operation(summary ="获取费用统计")
    public Result<Map<String, Object>> feeStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        List<FeeBill> allBills = feeBillService.list();
        
        // 总金额
        BigDecimal totalAmount = allBills.stream()
                .map(FeeBill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalAmount", totalAmount);
        
        // 已缴金额
        BigDecimal paidAmount = allBills.stream()
                .map(FeeBill::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("paidAmount", paidAmount);
        
        // 未缴金额
        BigDecimal unpaidAmount = totalAmount.subtract(paidAmount);
        result.put("unpaidAmount", unpaidAmount);
        
        // 账单总数
        result.put("totalCount", allBills.size());
        
        // 已缴费账单数
        long paidCount = allBills.stream()
                .filter(b -> b.getStatus() == 1)
                .count();
        result.put("paidCount", paidCount);
        
        // 未缴费账单数
        long unpaidCount = allBills.stream()
                .filter(b -> b.getStatus() == 0)
                .count();
        result.put("unpaidCount", unpaidCount);
        
        return Result.success(result);
    }

    /**
     * 获取投诉统计
     */
    @GetMapping("/complaint")
    @Operation(summary ="获取投诉统计")
    public Result<Map<String, Object>> complaintStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        List<Complaint> allComplaints = complaintService.list();
        
        // 按类型统计
        Map<Integer, Long> countByType = allComplaints.stream()
                .collect(Collectors.groupingBy(Complaint::getType, Collectors.counting()));
        result.put("countByType", countByType);
        
        // 按状态统计
        Map<Integer, Long> countByStatus = allComplaints.stream()
                .collect(Collectors.groupingBy(Complaint::getStatus, Collectors.counting()));
        result.put("countByStatus", countByStatus);
        
        // 总数
        result.put("totalCount", allComplaints.size());
        
        // 待处理数
        long pendingCount = allComplaints.stream()
                .filter(c -> c.getStatus() == 0)
                .count();
        result.put("pendingCount", pendingCount);
        
        // 处理中数
        long processingCount = allComplaints.stream()
                .filter(c -> c.getStatus() == 1)
                .count();
        result.put("processingCount", processingCount);
        
        // 已处理数
        long completedCount = allComplaints.stream()
                .filter(c -> c.getStatus() == 2)
                .count();
        result.put("completedCount", completedCount);
        
        return Result.success(result);
    }

    /**
     * 获取车位统计
     */
    @GetMapping("/parking")
    @Operation(summary ="获取车位统计")
    public Result<Map<String, Object>> parkingStatistics() {
        Map<String, Object> result = new HashMap<>();

        List<Parking> allParkings = parkingService.list();

        // 总数
        int totalCount = allParkings.size();
        result.put("totalCount", totalCount);

        // 按状态统计：0=空闲, 1=已出租, 2=已出售
        Map<String, String> statusNameMap = new HashMap<>();
        statusNameMap.put("0", "空闲");
        statusNameMap.put("1", "已出租");
        statusNameMap.put("2", "已出售");

        Map<Integer, Long> countByStatus = allParkings.stream()
                .collect(Collectors.groupingBy(Parking::getStatus, Collectors.counting()));

        List<Map<String, Object>> statusData = new ArrayList<>();
        statusNameMap.forEach((key, name) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("value", countByStatus.getOrDefault(Integer.parseInt(key), 0L));
            statusData.add(item);
        });
        result.put("statusData", statusData);

        long freeCount = countByStatus.getOrDefault(0, 0L);
        long rentedCount = countByStatus.getOrDefault(1, 0L);
        long soldCount = countByStatus.getOrDefault(2, 0L);
        result.put("freeCount", freeCount);
        result.put("rentedCount", rentedCount);
        result.put("soldCount", soldCount);
        result.put("usageRate", totalCount > 0 ? Math.round((totalCount - freeCount) * 100.0 / totalCount) : 0);

        // 按类型统计：1=地面, 2=地下
        Map<Integer, Long> countByType = allParkings.stream()
                .filter(p -> p.getType() != null)
                .collect(Collectors.groupingBy(Parking::getType, Collectors.counting()));

        List<Map<String, Object>> typeData = new ArrayList<>();
        Map<String, Object> groundItem = new HashMap<>();
        groundItem.put("name", "地面");
        groundItem.put("value", countByType.getOrDefault(1, 0L));
        typeData.add(groundItem);
        Map<String, Object> undergroundItem = new HashMap<>();
        undergroundItem.put("name", "地下");
        undergroundItem.put("value", countByType.getOrDefault(2, 0L));
        typeData.add(undergroundItem);
        result.put("typeData", typeData);

        // 按区域统计
        Map<String, List<Parking>> groupByArea = allParkings.stream()
                .filter(p -> p.getArea() != null && !p.getArea().isEmpty())
                .collect(Collectors.groupingBy(Parking::getArea));

        List<String> areaNames = new ArrayList<>(groupByArea.keySet());
        Collections.sort(areaNames);
        List<Long> areaTotal = new ArrayList<>();
        List<Long> areaUsed = new ArrayList<>();

        for (String area : areaNames) {
            List<Parking> areaParkings = groupByArea.get(area);
            areaTotal.add((long) areaParkings.size());
            long used = areaParkings.stream().filter(p -> p.getStatus() != null && p.getStatus() != 0).count();
            areaUsed.add(used);
        }
        result.put("areaNames", areaNames);
        result.put("areaTotal", areaTotal);
        result.put("areaUsed", areaUsed);

        return Result.success(result);
    }
}
