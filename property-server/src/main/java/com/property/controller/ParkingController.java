package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.dto.ParkingRentDTO;
import com.property.dto.ParkingSellDTO;
import com.property.entity.Parking;
import com.property.service.ParkingService;
import com.property.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/parking")
@Tag(name = "车位管理")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private UserService userService;

    private void fillParkingNames(List<Parking> parkings) {
        if (parkings == null || parkings.isEmpty()) {
            return;
        }
        Set<Long> ownerIds = new HashSet<>();
        for (Parking parking : parkings) {
            if (parking.getOwnerId() != null) {
                ownerIds.add(parking.getOwnerId());
            }
        }
        if (ownerIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = new HashMap<>();
        userService.listByIds(ownerIds).forEach(user -> nameMap.put(user.getId(), user.getRealName()));
        for (Parking parking : parkings) {
            parking.setOwnerName(nameMap.getOrDefault(parking.getOwnerId(), ""));
        }
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询车位列表")
    public Result<Page<Parking>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type) {

        Page<Parking> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Parking> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(area), Parking::getArea, area)
                .eq(status != null, Parking::getStatus, status)
                .eq(type != null, Parking::getType, type)
                .orderByAsc(Parking::getArea)
                .orderByAsc(Parking::getParkingNo);

        Page<Parking> result = parkingService.page(page, queryWrapper);
        fillParkingNames(result.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询车位")
    public Result<Parking> getById(@PathVariable Long id) {
        return Result.success(parkingService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增车位")
    public Result<Parking> create(@RequestBody Parking parking) {
        parking.setStatus(0);
        parkingService.save(parking);
        return Result.success(parking);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新车位")
    public Result<Parking> update(@PathVariable Long id, @RequestBody Parking parking) {
        parking.setId(id);
        parkingService.updateById(parking);
        return Result.success(parking);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除车位")
    public Result<Void> delete(@PathVariable Long id) {
        parkingService.removeById(id);
        return Result.success();
    }

    @PutMapping("/{id}/rent")
    @Operation(summary = "租赁车位")
    public Result<Parking> rent(@PathVariable Long id, @Valid @RequestBody ParkingRentDTO rentDTO) {
        Parking parking = parkingService.getById(id);
        if (parking == null) {
            return Result.error("车位不存在");
        }
        if (parking.getStatus() != null && parking.getStatus() != 0) {
            return Result.error("车位不可租赁");
        }

        parking.setOwnerId(rentDTO.getOwnerId());
        parking.setCarNumber(rentDTO.getCarNumber());
        parking.setStartDate(rentDTO.getStartDate());
        parking.setEndDate(rentDTO.getEndDate());
        parking.setStatus(1);
        parkingService.updateById(parking);
        return Result.success(parking);
    }

    @PutMapping("/{id}/sell")
    @Operation(summary = "出售车位")
    public Result<Parking> sell(@PathVariable Long id, @Valid @RequestBody ParkingSellDTO sellDTO) {
        Parking parking = parkingService.getById(id);
        if (parking == null) {
            return Result.error("车位不存在");
        }
        if (parking.getStatus() != null && parking.getStatus() != 0) {
            return Result.error("车位不可出售");
        }

        parking.setOwnerId(sellDTO.getOwnerId());
        parking.setCarNumber(sellDTO.getCarNumber());
        parking.setStatus(2);
        parkingService.updateById(parking);
        return Result.success(parking);
    }

    @PutMapping("/{id}/return")
    @Operation(summary = "退租退还车位")
    public Result<Parking> returnParking(@PathVariable Long id) {
        Parking parking = parkingService.getById(id);
        if (parking == null) {
            return Result.error("车位不存在");
        }

        parking.setOwnerId(null);
        parking.setCarNumber(null);
        parking.setStartDate(null);
        parking.setEndDate(null);
        parking.setStatus(0);
        parkingService.updateById(parking);
        return Result.success(parking);
    }
}
