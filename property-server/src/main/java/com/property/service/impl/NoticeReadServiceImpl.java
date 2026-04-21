package com.property.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.property.entity.NoticeRead;
import com.property.mapper.NoticeReadMapper;
import com.property.service.NoticeReadService;
import org.springframework.stereotype.Service;

@Service
public class NoticeReadServiceImpl extends ServiceImpl<NoticeReadMapper, NoticeRead> implements NoticeReadService {
}
