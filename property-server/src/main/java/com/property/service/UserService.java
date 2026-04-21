package com.property.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.property.entity.User;

public interface UserService extends IService<User> {
    
    /**
     * 根据用户名获取用户
     * @param username 用户名
     * @return 用户对象
     */
    User getByUsername(String username);
}
