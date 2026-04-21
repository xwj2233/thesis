package com.property.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.property.entity.FeeBill;
import com.property.mapper.FeeBillMapper;
import com.property.service.FeeBillService;
import org.springframework.stereotype.Service;

@Service
public class FeeBillServiceImpl extends ServiceImpl<FeeBillMapper, FeeBill> implements FeeBillService {
}
