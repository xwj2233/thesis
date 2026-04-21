package com.property.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.property.entity.FeeType;
import com.property.mapper.FeeTypeMapper;
import com.property.service.FeeTypeService;
import org.springframework.stereotype.Service;

@Service
public class FeeTypeServiceImpl extends ServiceImpl<FeeTypeMapper, FeeType> implements FeeTypeService {
}
