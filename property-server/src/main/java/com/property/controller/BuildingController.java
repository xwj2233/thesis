package com.property.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property.common.Result;
import com.property.entity.Building;
import com.property.service.BuildingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 楼栋管理控制器
 */
@RestController
@RequestMapping("/api/building")
@Tag(name = "楼栋管理")
public class BuildingController {

    @Autowired
    private BuildingService buildingService;

    /**
     * 分页查询楼栋列表
     */
    @GetMapping("/list")
    @Operation(summary ="分页查询楼栋列表")
    public Result<Page<Building>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String buildingName) {
        
        Page<Building> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Building> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(buildingName), Building::getBuildingName, buildingName)
                .orderByAsc(Building::getBuildingName);
        
        Page<Building> result = buildingService.page(page, queryWrapper);
        return Result.success(result);
    }

    /**
     * 获取所有楼栋(下拉框用)
     */
    @GetMapping("/all")
    @Operation(summary ="获取所有楼栋")
    public Result<List<Building>> all() {
        List<Building> list = buildingService.list();
        return Result.success(list);
    }

    /**
     * 根据ID查询楼栋
     */
    @GetMapping("/{id}")
    @Operation(summary ="根据ID查询楼栋")
    public Result<Building> getById(@PathVariable Long id) {
        Building building = buildingService.getById(id);
        return Result.success(building);
    }

    /**
     * 新增楼栋
     */
    @PostMapping
    @Operation(summary ="新增楼栋")
    public Result<Building> create(@RequestBody Building building) {
        buildingService.save(building);
        return Result.success(building);
    }

    /**
     * 更新楼栋
     */
    @PutMapping("/{id}")
    @Operation(summary ="更新楼栋")
    public Result<Building> update(@PathVariable Long id, @RequestBody Building building) {
        building.setId(id);
        buildingService.updateById(building);
        return Result.success(building);
    }

    /**
     * 删除楼栋
     */
    @DeleteMapping("/{id}")
    @Operation(summary ="删除楼栋")
    public Result<Void> delete(@PathVariable Long id) {
        buildingService.removeById(id);
        return Result.success();
    }
}
