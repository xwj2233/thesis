package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.dto.HouseBindOwnerDTO;
import com.property.entity.House;
import com.property.entity.User;
import com.property.service.HouseService;
import com.property.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/house")
@Tag(name = "房屋管理")
public class HouseController {

    @Autowired
    private HouseService houseService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    @Operation(summary = "分页查询房屋列表")
    public Result<Page<House>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String ownerName) {

        Page<House> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<House> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(buildingId != null, House::getBuildingId, buildingId)
                .eq(status != null, House::getStatus, status)
                .like(StringUtils.hasText(ownerName), House::getOwnerName, ownerName)
                .orderByAsc(House::getBuildingId)
                .orderByAsc(House::getUnitNumber)
                .orderByAsc(House::getRoomNumber);

        return Result.success(houseService.page(page, queryWrapper));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询房屋")
    public Result<House> getById(@PathVariable Long id) {
        return Result.success(houseService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增房屋")
    public Result<House> create(@RequestBody House house) {
        houseService.save(house);
        return Result.success(house);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新房屋")
    public Result<House> update(@PathVariable Long id, @RequestBody House house) {
        house.setId(id);
        houseService.updateById(house);
        return Result.success(house);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除房屋")
    public Result<Void> delete(@PathVariable Long id) {
        houseService.removeById(id);
        return Result.success();
    }

    @PutMapping("/{id}/bindOwner")
    @Operation(summary = "绑定业主")
    public Result<House> bindOwner(@PathVariable Long id, @Valid @RequestBody HouseBindOwnerDTO bindOwnerDTO) {
        House house = houseService.getById(id);
        if (house == null) {
            return Result.error("房屋不存在");
        }

        User owner = userService.getById(bindOwnerDTO.getOwnerId());
        if (owner == null) {
            return Result.error("业主不存在");
        }

        house.setOwnerId(bindOwnerDTO.getOwnerId());
        house.setOwnerName(owner.getRealName());
        house.setOwnerPhone(owner.getPhone());
        house.setStatus(1);
        houseService.updateById(house);
        return Result.success(house);
    }
}
