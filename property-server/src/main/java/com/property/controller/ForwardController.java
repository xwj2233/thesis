package com.property.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前端路由转发控制器
 * 将非API请求转发到index.html，支持Vue Router的History模式
 */
@Controller
public class ForwardController {

    @GetMapping(value = {"/", "/login", "/dashboard", "/user", "/building",
            "/house", "/notice", "/repair", "/parking", "/visitor",
            "/fee", "/complaint", "/statistics"})
    public String forward() {
        return "forward:/index.html";
    }
}
