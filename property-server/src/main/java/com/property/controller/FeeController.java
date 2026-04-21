package com.property.controller;

import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.dto.FeeGenerateDTO;
import com.property.dto.FeePayDTO;
import com.property.entity.Building;
import com.property.entity.FeeBill;
import com.property.entity.FeeType;
import com.property.entity.House;
import com.property.entity.User;
import com.property.service.BuildingService;
import com.property.service.FeeBillService;
import com.property.service.FeeTypeService;
import com.property.service.HouseService;
import com.property.vo.FeeBillExportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/fee")
@Tag(name = "费用管理")
public class FeeController {

    @Autowired
    private FeeTypeService feeTypeService;

    @Autowired
    private FeeBillService feeBillService;

    @Autowired
    private HouseService houseService;

    @Autowired
    private BuildingService buildingService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private void fillBillNames(List<FeeBill> bills) {
        if (bills == null || bills.isEmpty()) {
            return;
        }

        Set<Long> houseIds = bills.stream().map(FeeBill::getHouseId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> feeTypeIds = bills.stream().map(FeeBill::getFeeTypeId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, House> houseMap = new HashMap<>();
        Map<Long, Building> buildingMap = new HashMap<>();

        if (!houseIds.isEmpty()) {
            List<House> houses = houseService.listByIds(houseIds);
            houses.forEach(house -> houseMap.put(house.getId(), house));
            Set<Long> buildingIds = houses.stream().map(House::getBuildingId).filter(Objects::nonNull).collect(Collectors.toSet());
            if (!buildingIds.isEmpty()) {
                buildingService.listByIds(buildingIds).forEach(building -> buildingMap.put(building.getId(), building));
            }
        }

        Map<Long, String> feeTypeNameMap = new HashMap<>();
        if (!feeTypeIds.isEmpty()) {
            feeTypeService.listByIds(feeTypeIds).forEach(feeType -> feeTypeNameMap.put(feeType.getId(), feeType.getTypeName()));
        }

        for (FeeBill bill : bills) {
            if (bill.getHouseId() != null) {
                House house = houseMap.get(bill.getHouseId());
                if (house != null) {
                    Building building = buildingMap.get(house.getBuildingId());
                    String buildingName = building != null ? building.getBuildingName() : "";
                    bill.setHouseName(buildingName + house.getUnitNumber() + house.getRoomNumber() + "室");
                }
            }
            if (bill.getFeeTypeId() != null) {
                bill.setFeeTypeName(feeTypeNameMap.getOrDefault(bill.getFeeTypeId(), "未知"));
            }
        }
    }

    private String generateBillNo() {
        String dateStr = DateUtil.format(new Date(), "yyyyMMdd");
        long count = feeBillService.lambdaQuery()
                .likeRight(FeeBill::getBillNo, "FE" + dateStr)
                .count();
        return "FE" + dateStr + String.format("%04d", count + 1);
    }

    @GetMapping("/feeType/list")
    @Operation(summary = "获取费用类型列表")
    public Result<List<FeeType>> listFeeTypes() {
        return Result.success(feeTypeService.list());
    }

    @PostMapping("/feeType")
    @Operation(summary = "新增费用类型")
    public Result<FeeType> createFeeType(@RequestBody FeeType feeType) {
        feeType.setStatus(1);
        feeType.setCreateTime(LocalDateTime.now());
        feeTypeService.save(feeType);
        return Result.success(feeType);
    }

    @DeleteMapping("/feeType/{id}")
    @Operation(summary = "删除费用类型")
    public Result<Void> deleteFeeType(@PathVariable Long id) {
        feeTypeService.removeById(id);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询账单列表")
    public Result<Page<FeeBill>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long houseId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long feeTypeId,
            @RequestParam(required = false) String billMonth,
            @RequestParam(required = false) Integer status) {

        Page<FeeBill> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FeeBill> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(houseId != null, FeeBill::getHouseId, houseId)
                .eq(userId != null, FeeBill::getUserId, userId)
                .eq(feeTypeId != null, FeeBill::getFeeTypeId, feeTypeId)
                .eq(billMonth != null, FeeBill::getBillMonth, billMonth)
                .eq(status != null, FeeBill::getStatus, status)
                .orderByAsc(FeeBill::getStatus)
                .orderByDesc(FeeBill::getCreateTime);

        Page<FeeBill> result = feeBillService.page(page, queryWrapper);
        fillBillNames(result.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询账单")
    public Result<FeeBill> getById(@PathVariable Long id) {
        return Result.success(feeBillService.getById(id));
    }

    @PostMapping("/generate")
    @Operation(summary = "生成账单")
    public Result<FeeBill> generate(@Valid @RequestBody FeeGenerateDTO generateDTO) {
        House house = houseService.getById(generateDTO.getHouseId());
        if (house == null) {
            return Result.error("房屋不存在");
        }

        FeeBill feeBill = new FeeBill();
        feeBill.setBillNo(generateBillNo());
        feeBill.setHouseId(generateDTO.getHouseId());
        feeBill.setUserId(generateDTO.getUserId() != null ? generateDTO.getUserId() : house.getOwnerId());
        feeBill.setFeeTypeId(generateDTO.getFeeTypeId());
        feeBill.setBillMonth(generateDTO.getBillMonth());
        feeBill.setUsageAmount(generateDTO.getUsageAmount());
        feeBill.setAmount(generateDTO.getAmount());
        feeBill.setPaidAmount(BigDecimal.ZERO);
        feeBill.setStatus(0);
        feeBillService.save(feeBill);
        return Result.success(feeBill);
    }

    @PutMapping("/{id}/pay")
    @Operation(summary = "缴费")
    public Result<FeeBill> pay(@PathVariable Long id, @Valid @RequestBody FeePayDTO payDTO) {
        FeeBill feeBill = feeBillService.getById(id);
        if (feeBill == null) {
            return Result.error("账单不存在");
        }
        if (feeBill.getStatus() != null && feeBill.getStatus() == 1) {
            return Result.error("账单已缴费");
        }

        BigDecimal amount = feeBill.getAmount() == null ? BigDecimal.ZERO : feeBill.getAmount();
        BigDecimal paidAmount = payDTO.getPaidAmount();
        if (paidAmount.compareTo(amount) > 0) {
            return Result.error("实缴金额不能大于应缴金额");
        }

        feeBill.setPaidAmount(paidAmount);
        feeBill.setStatus(paidAmount.compareTo(amount) == 0 ? 1 : 2);
        feeBill.setPayMethod(payDTO.getPayMethod());
        feeBill.setPayTime(LocalDateTime.now());
        feeBillService.updateById(feeBill);
        return Result.success(feeBill);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的账单")
    public Result<Page<FeeBill>> myBills(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        User currentUser = getCurrentUser();
        Page<FeeBill> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FeeBill> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FeeBill::getUserId, currentUser.getId())
                .orderByAsc(FeeBill::getStatus)
                .orderByDesc(FeeBill::getCreateTime);

        Page<FeeBill> result = feeBillService.page(page, queryWrapper);
        fillBillNames(result.getRecords());
        return Result.success(result);
    }

    @GetMapping("/arrears")
    @Operation(summary = "获取欠费统计")
    public Result<Map<String, Object>> getArrears() {
        List<FeeBill> unpaidBills = feeBillService.lambdaQuery()
                .in(FeeBill::getStatus, 0, 2)
                .list();

        BigDecimal totalArrears = unpaidBills.stream()
                .map(bill -> {
                    BigDecimal amount = bill.getAmount() == null ? BigDecimal.ZERO : bill.getAmount();
                    BigDecimal paid = bill.getPaidAmount() == null ? BigDecimal.ZERO : bill.getPaidAmount();
                    return amount.subtract(paid);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", unpaidBills.size());
        result.put("totalAmount", totalArrears);
        return Result.success(result);
    }

    @GetMapping("/export")
    @Operation(summary = "导出费用账单")
    public void exportBills(
            HttpServletResponse response,
            @RequestParam(required = false) Long houseId,
            @RequestParam(required = false) Long feeTypeId,
            @RequestParam(required = false) String billMonth,
            @RequestParam(required = false) Integer status) throws Exception {

        LambdaQueryWrapper<FeeBill> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(houseId != null, FeeBill::getHouseId, houseId)
                .eq(feeTypeId != null, FeeBill::getFeeTypeId, feeTypeId)
                .eq(billMonth != null, FeeBill::getBillMonth, billMonth)
                .eq(status != null, FeeBill::getStatus, status)
                .orderByDesc(FeeBill::getCreateTime);

        List<FeeBill> bills = feeBillService.list(queryWrapper);
        Map<Long, String> feeTypeMap = feeTypeService.list().stream()
                .collect(Collectors.toMap(FeeType::getId, FeeType::getTypeName));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<FeeBillExportVO> exportList = bills.stream().map(bill -> {
            FeeBillExportVO vo = new FeeBillExportVO();
            vo.setBillNo(bill.getBillNo());
            vo.setHouseId(bill.getHouseId());
            vo.setFeeTypeName(feeTypeMap.getOrDefault(bill.getFeeTypeId(), "未知"));
            vo.setBillMonth(bill.getBillMonth());
            vo.setUsageAmount(bill.getUsageAmount() != null ? bill.getUsageAmount().toString() : "");
            vo.setAmount(bill.getAmount() != null ? bill.getAmount().toString() : "0");
            vo.setPaidAmount(bill.getPaidAmount() != null ? bill.getPaidAmount().toString() : "0");
            vo.setStatusText(bill.getStatus() != null && bill.getStatus() == 1 ? "已缴费" : "未缴费");
            vo.setPayMethod(bill.getPayMethod() != null ? bill.getPayMethod() : "");
            vo.setPayTime(bill.getPayTime() != null ? bill.getPayTime().format(formatter) : "");
            vo.setCreateTime(bill.getCreateTime() != null ? bill.getCreateTime().format(formatter) : "");
            return vo;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("fee-bills", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), FeeBillExportVO.class)
                .sheet("fee-bills")
                .doWrite(exportList);
    }
}
