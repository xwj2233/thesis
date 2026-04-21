# 项目基础信息
- 项目名称：从代码目录和多份文档可确认项目为“小区物业管理系统”；后续如论文题目统一为“社区管理系统”，建议人工在论文中统一命名口径。
- 项目类型：基于 Spring Boot + Vue 3 的前后端分离 Web 管理系统
- 项目所属类别：计算机软件类
- 开发背景：从 `项目使用文档.md`、`项目落地说明.md`、数据库脚本 `sql/property_db.sql` 以及前后端模块结构可确认，项目面向小区/社区物业管理场景，涵盖住户管理、楼栋房屋管理、公告通知、报修处理、投诉建议、费用账单、车位管理、访客管理和统计分析等业务。
- 主要解决的问题：解决物业管理中用户与房屋信息分散、公告发布不统一、报修与投诉缺少闭环管理、费用账单生成与缴费记录不便追踪、车位状态维护困难、访客登记不便管理、统计信息不直观等问题。
- 面向用户：管理员、物业人员、业主；公开接口还面向未登录访客提供部分公开数据展示。

# 技术栈
- 后端技术：Java 17、Spring Boot 3.2.3、Spring MVC、Spring Security、Jakarta Validation、MyBatis-Plus 3.5.7、MyBatis-Spring 3.0.3、JJWT 0.12.5、Lombok
- 前端技术：Vue 3.5.25、Vue Router 4.6.4、Pinia 3.0.4、Element Plus 2.13.2、Axios 1.13.5、ECharts 6.0.0、Vite 7.3.1
- 数据库：MySQL 8.0（配置项 `spring.datasource.url` 默认连接 `property_db`）
- 中间件/工具：Knife4j 4.4.0、Hutool 5.8.26、EasyExcel 3.3.4、Playwright 1.59.1、Maven、npm、Vite
- 开发环境：JDK 17、MySQL 8.0、Node.js 16+（文档中给出）、Maven 3.6+（文档中给出）；服务端口为 `server.port=8011`

# 系统功能模块
## 模块1
- 模块名称：认证与账户管理模块
- 功能说明：实现用户登录、注册、获取当前登录用户信息、修改密码。注册时默认将用户角色设置为业主；登录成功后签发 JWT token。
- 涉及接口/类：
  - 控制器：`com.property.controller.AuthController`
  - 接口：`POST /api/auth/login`、`POST /api/auth/register`、`GET /api/auth/info`、`PUT /api/auth/password`
  - DTO：`LoginDTO`、`PasswordDTO`、`UserDTO`
  - 安全类：`com.property.security.JwtUtils`、`com.property.security.JwtFilter`
- 涉及数据表：`sys_user`、`sys_role`
- 典型业务流程：用户输入用户名和密码 -> `AuthController.login` 查询 `sys_user` -> 使用 `PasswordEncoder` 校验密码 -> 校验用户状态 -> `JwtUtils.generateToken` 生成 token -> 前端保存 token 并通过请求头访问后续接口。

## 模块2
- 模块名称：用户管理模块
- 功能说明：实现用户分页查询、按用户名/手机号/状态/楼栋筛选、按 ID 查询、新增、更新、删除；分页结果会清除密码字段。
- 涉及接口/类：
  - 控制器：`com.property.controller.UserController`
  - 接口：`GET /api/user/list`、`GET /api/user/{id}`、`POST /api/user`、`PUT /api/user/{id}`、`DELETE /api/user/{id}`
  - 服务：`com.property.service.UserService`、`HouseService`
- 涉及数据表：`sys_user`、`house`
- 典型业务流程：管理员查询用户列表 -> 后端通过 `LambdaQueryWrapper<User>` 按条件拼装查询 -> 若带楼栋筛选则先从 `house` 中查出该楼栋下业主 ID -> 调用 `userService.page(page, queryWrapper)` 返回分页数据。

## 模块3
- 模块名称：楼栋管理模块
- 功能说明：实现楼栋分页查询、全部楼栋查询、按 ID 查询、新增、更新、删除。
- 涉及接口/类：
  - 控制器：`com.property.controller.BuildingController`
  - 接口：`GET /api/building/list`、`GET /api/building/all`、`GET /api/building/{id}`、`POST /api/building`、`PUT /api/building/{id}`、`DELETE /api/building/{id}`
- 涉及数据表：`building`
- 典型业务流程：管理员进入楼栋管理页面 -> 前端调用 `src/api/house.js` 或相关 API 文件 -> 后端按楼栋名称/状态等条件分页返回数据（代码中具体筛选条件以控制器实现为准）。

## 模块4
- 模块名称：房屋管理模块
- 功能说明：实现房屋分页查询、按楼栋/状态/业主姓名筛选、按 ID 查询、新增、更新、删除，以及绑定业主信息。
- 涉及接口/类：
  - 控制器：`com.property.controller.HouseController`
  - 接口：`GET /api/house/list`、`GET /api/house/{id}`、`POST /api/house`、`PUT /api/house/{id}`、`DELETE /api/house/{id}`、`PUT /api/house/{id}/bindOwner`
  - DTO：`HouseBindOwnerDTO`
- 涉及数据表：`house`、`sys_user`、`building`
- 典型业务流程：管理员新增房屋 -> 业主账户创建完成后执行 `bindOwner` -> 后端根据 `ownerId` 查询用户 -> 将 `owner_id`、`owner_name`、`owner_phone` 写回 `house`，并把 `status` 设为已入住状态。

## 模块5
- 模块名称：公告管理模块
- 功能说明：实现公告分页查询、按标题/类型/状态筛选、详情查看、新增、更新、删除、发布/取消发布、置顶/取消置顶、标记已读、统计未读数量；查看详情时会累加浏览量。
- 涉及接口/类：
  - 控制器：`com.property.controller.NoticeController`
  - 接口：`GET /api/notice/list`、`GET /api/notice/{id}`、`POST /api/notice`、`PUT /api/notice/{id}`、`DELETE /api/notice/{id}`、`PUT /api/notice/{id}/status`、`PUT /api/notice/{id}/top`、`POST /api/notice/{id}/read`、`GET /api/notice/unread/count`
  - DTO：`NoticeStatusDTO`
  - 服务：`NoticeService`、`NoticeReadService`
- 涉及数据表：`notice`、`notice_read`、`sys_user`
- 典型业务流程：物业人员或管理员创建公告 -> 设置状态和是否置顶 -> 发布时写入 `publish_time` -> 业主查看公告详情 -> `view_count` 增加 -> 业主点击已读后在 `notice_read` 中保存阅读记录。

## 模块6
- 模块名称：报修管理模块
- 功能说明：实现报修工单分页查询、按状态/类型/用户筛选、按 ID 查询、提交报修、派单、完成维修、评价、取消、查看个人报修记录。
- 涉及接口/类：
  - 控制器：`com.property.controller.RepairController`
  - 接口：`GET /api/repair/list`、`GET /api/repair/{id}`、`POST /api/repair`、`PUT /api/repair/{id}/assign`、`PUT /api/repair/{id}/complete`、`PUT /api/repair/{id}/rating`、`PUT /api/repair/{id}/cancel`、`GET /api/repair/my`
  - DTO：`RepairDTO`、`RepairAssignDTO`、`RepairCompleteDTO`、`RepairRatingDTO`
- 涉及数据表：`repair`、`sys_user`、`house`
- 典型业务流程：业主提交报修 -> `generateRepairNo()` 生成如 `BXyyyyMMdd0001` 的报修编号 -> 管理端派单给处理人 -> 处理完成后写入 `feedback` 和 `complete_time` -> 业主进行评分和评价；也支持取消报修流程。

## 模块7
- 模块名称：投诉建议模块
- 功能说明：实现投诉建议提交、分页查询、按类型/状态/用户筛选、受理、处理、关闭、评分评价、查看个人投诉记录。
- 涉及接口/类：
  - 控制器：`com.property.controller.ComplaintController`
  - 接口：`GET /api/complaint/list`、`GET /api/complaint/{id}`、`POST /api/complaint`、`PUT /api/complaint/{id}/accept`、`PUT /api/complaint/{id}/handle`、`PUT /api/complaint/{id}/close`、`PUT /api/complaint/{id}/rating`、`GET /api/complaint/my`
  - DTO：`ComplaintDTO`、`ComplaintHandleDTO`、`ComplaintRatingDTO`
- 涉及数据表：`complaint`、`sys_user`、`house`
- 典型业务流程：业主提交投诉建议 -> `generateComplaintNo()` 生成投诉单号 -> 物业人员受理并写入处理人及受理时间 -> 处理完成后写入处理结果 -> 业主评分或关闭。

## 模块8
- 模块名称：费用管理模块
- 功能说明：实现费用类型管理、账单生成、账单分页查询、按房屋/用户/费用类型/账期/状态筛选、缴费、查看个人账单、欠费统计、账单导出。
- 涉及接口/类：
  - 控制器：`com.property.controller.FeeController`
  - 接口：`GET /api/fee/feeType/list`、`POST /api/fee/feeType`、`DELETE /api/fee/feeType/{id}`、`GET /api/fee/list`、`GET /api/fee/{id}`、`POST /api/fee/generate`、`PUT /api/fee/{id}/pay`、`GET /api/fee/my`、`GET /api/fee/arrears`、`GET /api/fee/export`
  - DTO：`FeeGenerateDTO`、`FeePayDTO`
  - VO：`com.property.vo.FeeBillExportVO`
- 涉及数据表：`fee_type`、`fee_bill`、`house`、`building`、`sys_user`
- 典型业务流程：管理员维护费用类型 -> 为指定房屋生成账单并自动生成 `bill_no` -> 业主查看个人账单 -> 发起缴费 -> 系统根据 `paidAmount` 与 `amount` 的比较结果将账单状态更新为已缴或部分缴费 -> 可进一步执行欠费统计与 Excel 导出。

## 模块9
- 模块名称：车位管理模块
- 功能说明：实现车位分页查询、按区域/状态/类型筛选、按 ID 查询、新增、更新、删除、出租、出售、退租/归还。
- 涉及接口/类：
  - 控制器：`com.property.controller.ParkingController`
  - 接口：`GET /api/parking/list`、`GET /api/parking/{id}`、`POST /api/parking`、`PUT /api/parking/{id}`、`DELETE /api/parking/{id}`、`PUT /api/parking/{id}/rent`、`PUT /api/parking/{id}/sell`、`PUT /api/parking/{id}/return`
  - DTO：`ParkingRentDTO`、`ParkingSellDTO`
- 涉及数据表：`parking`、`sys_user`
- 典型业务流程：管理员新增车位 -> 空闲车位可出租或出售 -> 出租时写入业主、车牌、起止日期并置状态为 1 -> 出售时写入业主和车牌并置状态为 2 -> 归还后清空相关字段并置状态为 0。

## 模块10
- 模块名称：访客管理模块
- 功能说明：实现访客预约、签到、签出、取消预约、分页查询、查看详情、业主查看本房屋访客记录、业主审批通过/拒绝访客。
- 涉及接口/类：
  - 控制器：`com.property.controller.VisitorController`
  - 接口：`GET /api/visitor/list`、`GET /api/visitor/{id}`、`POST /api/visitor/reserve`、`POST /api/visitor/checkin`、`PUT /api/visitor/{id}/checkout`、`PUT /api/visitor/{id}/cancel`、`GET /api/visitor/my-house`、`PUT /api/visitor/{id}/approve`、`PUT /api/visitor/{id}/reject`
- 涉及数据表：`visitor`、`house`、`sys_user`
- 典型业务流程：访客预约信息写入 `visitor` -> 若为预约流程，业主通过 `approve` / `reject` 处理 `approve_status` -> 到访时可执行 `checkin`，系统写入 `visit_time` -> 离开时执行 `checkout` 写入 `leave_time`；预约也可取消。

## 模块11
- 模块名称：统计分析模块
- 功能说明：实现仪表盘汇总统计，以及报修、费用、投诉、车位等分类统计。
- 涉及接口/类：
  - 控制器：`com.property.controller.StatisticsController`
  - 接口：`GET /api/statistics/dashboard`、`GET /api/statistics/repair`、`GET /api/statistics/fee`、`GET /api/statistics/complaint`、`GET /api/statistics/parking`
  - VO：`DashboardVO`
- 涉及数据表：`sys_user`、`building`、`house`、`repair`、`complaint`、`fee_bill`、`parking`、`visitor`
- 典型业务流程：前端统计页请求各统计接口 -> 后端对业务表执行计数、分组、金额汇总 -> 将结果返回给 ECharts 页面进行展示。

## 模块12
- 模块名称：公开数据模块
- 功能说明：提供无需登录的公告列表、报修动态、费用摘要、投诉进展等公开信息接口。
- 涉及接口/类：
  - 控制器：`com.property.controller.PublicController`
  - 接口：`GET /api/public/notices`、`GET /api/public/repairs`、`GET /api/public/fee-summary`、`GET /api/public/complaints`
  - 内部 VO：`PublicRepairVO`、`PublicComplaintVO`、`PublicFeeSummaryVO`
- 涉及数据表：`notice`、`repair`、`fee_bill`、`complaint`
- 典型业务流程：未登录用户访问首页或公开页面 -> 前端调用 `/api/public/**` 接口 -> 后端返回已发布公告、匿名化报修列表、费用概览和投诉进展摘要。

# 数据库设计概览
- 数据库名称：`property_db`
- 主要数据表：`sys_role`、`sys_user`、`building`、`house`、`notice`、`notice_read`、`repair`、`parking`、`visitor`、`fee_type`、`fee_bill`、`complaint`
## 表1
- 表名：`sys_role`
- 作用：保存角色定义信息。
- 关键字段：`id`、`role_name`、`role_code`、`description`、`status`、`create_time`
- 与其他表关系：逻辑上通过 `sys_user.role_id` 被引用；数据库脚本中未定义外键。

## 表2
- 表名：`sys_user`
- 作用：保存系统账号、个人资料、角色和状态信息，是认证与业务关联主体表。
- 关键字段：`id`、`username`、`password`、`real_name`、`phone`、`email`、`avatar`、`gender`、`status`、`role_id`、`create_time`、`update_time`、`deleted`
- 与其他表关系：逻辑上关联 `sys_role`、`house.owner_id`、`repair.user_id/handler_id`、`complaint.user_id/handler_id`、`fee_bill.user_id`、`parking.owner_id`、`visitor.visit_user_id` 等。

## 表3
- 表名：`building`
- 作用：保存楼栋基本信息。
- 关键字段：`id`、`building_name`、`building_code`、`total_floors`、`total_units`、`address`、`description`、`deleted`
- 与其他表关系：逻辑上被 `house.building_id` 引用。

## 表4
- 表名：`house`
- 作用：保存房屋基本信息和房屋与业主绑定信息。
- 关键字段：`id`、`building_id`、`unit_number`、`room_number`、`floor`、`area`、`house_type`、`status`、`owner_id`、`owner_name`、`owner_phone`、`move_in_date`
- 与其他表关系：逻辑上关联 `building`、`sys_user`、`repair`、`complaint`、`fee_bill`、`visitor`。

## 表5
- 表名：`notice`
- 作用：保存公告主数据。
- 关键字段：`id`、`title`、`content`、`type`、`status`、`is_top`、`publish_time`、`publisher_id`、`view_count`
- 与其他表关系：逻辑上与 `notice_read.notice_id` 以及发布人 `sys_user.id` 有关联。

## 表6
- 表名：`notice_read`
- 作用：记录用户对公告的已读情况。
- 关键字段：`id`、`notice_id`、`user_id`、`read_time`
- 与其他表关系：逻辑上关联 `notice` 与 `sys_user`；联合唯一键 `uk_notice_user` 保证每个用户对同一公告只记录一次已读。

## 表7
- 表名：`repair`
- 作用：保存报修工单数据。
- 关键字段：`id`、`repair_no`、`user_id`、`house_id`、`type`、`title`、`description`、`images`、`status`、`handler_id`、`handle_time`、`complete_time`、`feedback`、`rating`、`rating_comment`、`timeout_hours`、`is_timeout`
- 与其他表关系：逻辑上关联 `sys_user` 和 `house`。

## 表8
- 表名：`parking`
- 作用：保存车位信息及租售状态。
- 关键字段：`id`、`parking_no`、`area`、`type`、`status`、`owner_id`、`price`、`rent_price`、`car_number`、`start_date`、`end_date`
- 与其他表关系：逻辑上与 `sys_user` 关联。

## 表9
- 表名：`visitor`
- 作用：保存访客预约、到访、审批和离场信息。
- 关键字段：`id`、`visitor_name`、`phone`、`id_card`、`car_number`、`visit_user_id`、`house_id`、`visit_reason`、`visit_time`、`leave_time`、`status`、`approve_status`、`register_id`
- 与其他表关系：逻辑上关联 `house` 和 `sys_user`。

## 表10
- 表名：`fee_type`
- 作用：保存费用类型配置数据。
- 关键字段：`id`、`type_name`、`type_code`、`unit_price`、`unit`、`description`、`status`
- 与其他表关系：逻辑上被 `fee_bill.fee_type_id` 引用。

## 表11
- 表名：`fee_bill`
- 作用：保存费用账单与缴费信息。
- 关键字段：`id`、`bill_no`、`house_id`、`user_id`、`fee_type_id`、`bill_month`、`usage_amount`、`amount`、`paid_amount`、`status`、`pay_time`、`pay_method`、`due_date`
- 与其他表关系：逻辑上关联 `house`、`sys_user`、`fee_type`。

## 表12
- 表名：`complaint`
- 作用：保存投诉/建议工单。
- 关键字段：`id`、`complaint_no`、`user_id`、`house_id`、`type`、`title`、`content`、`images`、`status`、`handler_id`、`handle_time`、`handle_result`、`complete_time`、`rating`、`rating_comment`
- 与其他表关系：逻辑上关联 `sys_user` 和 `house`。

# 系统架构与设计
- 总体架构：前后端分离 B/S 架构。后端使用 Spring Boot 构建 REST 风格接口，前端使用 Vue 3 构建单页应用；前端构建产物已经集成到后端静态资源目录，支持统一部署和统一访问入口。
- 分层设计：
  - 后端：`controller`（接口层）、`service` / `service.impl`（业务层）、`mapper`（数据访问层）、`entity`（实体层）、`dto`（请求参数对象）、`vo`（返回/导出对象）、`config`（配置层）、`security`（安全层）、`exception`（异常处理）、`common`（公共类）。
  - 前端：`views`（页面）、`api`（接口封装）、`router`（路由）、`store`（状态管理）、`utils`（请求工具）、`layout`（布局）、`components`（组件）。
- 模块划分：认证与账户、用户、楼栋、房屋、公告、报修、投诉建议、费用、车位、访客、统计分析、公开数据展示。
- 核心业务流程：
  - 登录认证流程
  - 房屋绑定业主流程
  - 报修提单—派单—处理—评价流程
  - 投诉提单—受理—处理—评价/关闭流程
  - 费用类型配置—账单生成—缴费—统计/导出流程
  - 车位出租/出售/归还流程
  - 访客预约—业主审批—签到—签出流程
  - 公告发布—查看—已读统计流程
- 权限设计：
  - 后端权限：`SecurityConfig` 中放行 `/api/auth/**`、`/api/public/**`、Swagger 文档、静态资源和 `/uploads/**`，其余接口需认证。
  - 前端权限：`src/router/index.js` 中通过 `meta.roles` 控制页面访问；例如用户管理仅管理员可见，楼栋/房屋/车位/统计对管理员和物业人员开放。
  - 业务级权限：部分接口在控制器中额外校验，例如访客审批要求当前用户必须是对应房屋业主。
- 异常处理/日志处理：`GlobalExceptionHandler` 统一处理 `BusinessException`、参数校验异常、系统异常；使用 `@Slf4j` 记录异常日志。代码中未看到完整操作日志链路，业务日志体系“代码中未明确体现”。
- 安全机制：
  - JWT 无状态认证：`JwtFilter` + `JwtUtils`
  - 密码加密：`BCryptPasswordEncoder`
  - 参数校验：多个接口使用 `@Valid` 和 DTO 校验
  - 前端统一拦截器：`src/utils/request.js` 自动附带 token、统一处理 401
  - 配置外置：数据库配置项支持环境变量，JWT 密钥支持环境变量
- 可画成系统架构图/流程图的内容：
  - 前后端分离总体架构图
  - 后端分层结构图（Controller-Service-Mapper-Entity）
  - 数据库 ER 图（用户、角色、房屋、楼栋、报修、投诉、账单、访客、车位、公告）
  - 登录认证流程图
  - 报修业务流程图
  - 费用生成与缴费流程图
  - 访客预约审批流程图

# 关键实现说明
- 登录/注册实现：
  - `AuthController.login` 通过 `userService.lambdaQuery().eq(User::getUsername, ...)` 查询用户，使用 `passwordEncoder.matches` 校验密码，检查 `status`，然后调用 `jwtUtils.generateToken(user.getUsername())` 返回 token。
  - `AuthController.register` 检查用户名和手机号是否已存在，设置 `roleId=3L`、`status=1`，加密密码后保存。
- 增删改查实现：
  - 多数模块使用 MyBatis-Plus 的 `save`、`updateById`、`removeById`、`getById`、`page` 实现基础 CRUD。
  - 典型控制器：`UserController`、`BuildingController`、`HouseController`、`NoticeController`、`ParkingController`。
- 分页/条件查询实现：
  - 统一使用 `Page<T>` + `LambdaQueryWrapper<T>`。
  - 支持按业务字段筛选，如报修按 `status/type/userId`，费用按 `houseId/userId/feeTypeId/billMonth/status`，访客按 `visitorName/status` 等。
- 文件上传/导出实现：
  - 文件上传：配置中存在 `file.upload-path` 和安全放行 `/uploads/**`，但仓库中未发现明确上传控制器或上传业务方法，因此“代码中未明确体现”。
  - 文件导出：`FeeController.exportBills` 使用 `EasyExcel` 导出费用账单。
- 权限控制实现：
  - 后端：`SecurityFilterChain` + `JwtFilter`
  - 前端：`router.beforeEach` + `meta.roles` + `useUserStore().fetchUserInfo()`
  - 业务内权限：访客审批依据房屋归属判断是否有权审批。
- 数据校验实现：
  - 控制器中大量使用 `@Valid @RequestBody`，如 `RepairDTO`、`RepairAssignDTO`、`RepairCompleteDTO`、`RepairRatingDTO`、`ComplaintDTO`、`ComplaintHandleDTO`、`ComplaintRatingDTO`、`FeeGenerateDTO`、`FeePayDTO`、`HouseBindOwnerDTO`、`ParkingRentDTO`、`ParkingSellDTO`、`NoticeStatusDTO` 等。
  - `GlobalExceptionHandler.handleValidException` 统一返回参数校验失败信息。
- 其他关键技术点：
  - 编号生成：报修、投诉、账单通过“日期 + 流水号”生成业务编号。
  - 逻辑删除：实体类使用 `@TableLogic` 对应 `deleted` 字段。
  - 非持久化展示字段：`Repair.userName`、`Repair.handlerName`、`Complaint.userName`、`Complaint.handlerName`、`FeeBill.houseName`、`FeeBill.feeTypeName`、`Visitor.visitUserName`、`Parking.ownerName` 等使用 `@TableField(exist = false)`。
  - 控制层组装展示数据：`fillRepairNames`、`fillComplaintNames`、`fillBillNames`、`fillParkingNames`、`fillVisitorNames`。
  - 统计实现：控制器直接聚合业务表数据返回，前端通过 ECharts 渲染图表。

# 面向毕业论文的内容提炼
## 1. 适合写入“绪论”的内容
- 研究背景：社区物业管理业务包含用户、房屋、公告、报修、费用、车位、访客等多个环节，传统线下管理方式存在效率低、流程留痕不足、统计分析困难等问题，因此需要开发基于 Web 的综合管理系统。
- 研究意义：构建统一的物业管理平台，能够提高业务处理效率、规范服务流程、强化数据集中管理，并为管理人员提供统计决策支持。
- 国内外或行业现状（如果代码无法体现则标注待补充）：需后续人工补充文献综述；当前仓库代码与文档中未提供系统性的国内外研究现状资料。
- 本课题研究目标：设计并实现一个覆盖物业日常管理核心业务的社区/小区物业管理系统，实现用户、房屋、公告、报修、投诉、费用、车位、访客、统计等模块的统一管理。
- 本课题拟解决的问题：解决物业业务流程分散、工单闭环不完整、费用管理不便、访客与车位状态难以统一维护、统计可视化不足等问题。

## 2. 适合写入“系统分析/需求分析”的内容
- 功能需求：
  - 用户认证与账户管理
  - 用户管理
  - 楼栋管理
  - 房屋管理与业主绑定
  - 公告发布与阅读统计
  - 报修工单处理
  - 投诉建议处理
  - 费用类型、账单、缴费与导出
  - 车位租售管理
  - 访客预约审批管理
  - 统计分析
  - 公开数据展示
- 非功能需求：
  - 安全性：登录认证、密码加密、JWT 鉴权、路由权限控制
  - 可维护性：前后端分离、后端分层、统一异常处理、统一响应结构
  - 可用性：基于 Element Plus 的后台页面和清晰的模块划分
  - 可测试性：已有接口测试和前端页面冒烟测试报告
- 用户角色分析：管理员、物业人员、业主、未登录访客（仅访问公开接口）
- 业务需求：业主侧关注报修、投诉、缴费、访客预约、公告阅读；物业人员和管理员侧关注基础数据维护、工单处理、统计查看、公告发布、车位与费用管理。

## 3. 适合写入“系统设计”的内容
- 系统总体设计：前后端分离 B/S 架构；Spring Boot 提供 REST 接口，Vue 3 提供页面和交互，MySQL 负责业务数据存储。
- 数据库设计：以 `sys_user`、`house`、`repair`、`complaint`、`fee_bill`、`visitor`、`parking`、`notice` 等表为核心，围绕“角色—用户—房屋—业务工单/账单”建立逻辑关系。
- 模块设计：系统可划分为认证、基础信息管理、服务工单管理、费用管理、资产管理、访客管理、统计展示、公开展示八类方向。
- 接口设计：接口命名采用 `/api/模块名/动作` 风格，大多为 REST 风格路径，统一返回 `Result`。
- 权限设计：后端使用 JWT + SecurityFilterChain，前端使用路由守卫 + 角色元信息控制页面访问。

## 4. 适合写入“系统实现”的内容
- 核心模块实现说明：
  - 登录认证模块基于 JWT 实现无状态认证。
  - 报修、投诉、费用模块具有明显的业务编号生成和状态流转逻辑。
  - 费用模块支持部分缴费与 Excel 导出。
  - 访客模块同时实现预约、审批、签到、签出等完整过程。
  - 统计模块直接从业务表聚合数据，形成仪表盘和统计图表。
- 关键类与方法：
  - `AuthController.login/register/info/changePassword`
  - `RepairController.generateRepairNo/create/assign/complete/rating/cancel`
  - `ComplaintController.generateComplaintNo/create/accept/handle/close/rating`
  - `FeeController.generateBillNo/generate/pay/exportBills`
  - `HouseController.bindOwner`
  - `VisitorController.approve/reject/checkin/checkout`
  - `StatisticsController.dashboard/repairStatistics/feeStatistics/complaintStatistics/parkingStatistics`
- 关键页面或接口：
  - 前端页面：`src/views/user/index.vue`、`src/views/house/index.vue`、`src/views/notice/index.vue`、`src/views/repair/index.vue`、`src/views/complaint/index.vue`、`src/views/fee/index.vue`、`src/views/parking/index.vue`、`src/views/visitor/index.vue`、`src/views/statistics/index.vue`
  - 关键接口：`/api/auth/login`、`/api/repair/**`、`/api/complaint/**`、`/api/fee/**`、`/api/visitor/**`
- 关键代码逻辑说明：
  - 控制层中存在大量基于 `LambdaQueryWrapper` 的条件查询。
  - 控制层中还承担了业务展示字段补齐逻辑和部分状态流转逻辑。
  - 前端通过 `request.js` 实现统一 token 注入和错误处理。

## 5. 适合写入“系统测试”的内容
- 可测试的功能点：登录、注册、用户管理、楼栋管理、房屋管理、业主绑定、公告发布与已读、报修流程、投诉流程、账单生成与缴费、车位租售、访客预约审批、统计接口。
- 建议的测试类型：功能测试、接口测试、页面冒烟测试、权限测试、业务流程测试、数据一致性测试。
- 可整理成测试用例的模块：报修、投诉、费用、访客、公告、用户、楼栋、房屋、车位、统计。
- 可展示的运行结果/页面结果：
  - 后端接口测试报告 `api-test-report.md`
  - 前端页面测试报告 `property-ui/ui-page-test-report.md`
  - 前端各模块页面运行截图
  - 账单导出文件 `tmp-fee-export.xlsx`
- 代码中是否已有测试或日志依据：
  - 已有测试依据：接口自动化测试报告显示通过 94 项；前端页面测试报告显示通过 54 项。
  - 代码中未明确体现 JUnit 单元测试类；主要测试依据为脚本和报告。

## 6. 适合写入“结论”的内容
- 已实现的目标：已实现社区/物业管理系统的核心业务模块，完成从账户管理到服务工单、费用、车位、访客、统计的整体闭环。
- 系统优点：功能覆盖较全；前后端分离结构清晰；权限控制基础完整；业务编号和流程状态较明确；具备接口与页面测试结果支撑。
- 当前不足：控制层业务逻辑偏多；业务状态码未统一枚举化；文件上传功能未在当前代码中明确体现；日志体系和审计能力较弱；单元测试代码未明确体现。
- 后续可改进方向：服务层重构、状态枚举化、完善操作日志、补充文件上传业务、增强权限粒度、增加单元测试和性能测试、优化数据库索引与查询性能。

# 可包装的创新点或特色
- 创新点/特色1：在一个完整的 Spring Boot + Vue 3 项目中覆盖了物业管理的多条核心业务线，并形成了报修、投诉、费用、访客等典型业务的闭环流程。
- 创新点/特色2：系统同时提供后台管理接口和公开数据接口，既服务内部管理，又支持未登录场景下的公告和业务概览展示。
- 创新点/特色3：仓库内已有接口自动化测试与前端页面自动点击测试结果，可直接作为本科毕业设计论文中系统测试章节的客观依据。
说明：必须基于真实项目内容提炼，不得空泛夸大。

# 论文题目建议
- 题目1：社区管理系统的设计与实现
- 题目2：小区物业管理系统设计与实现
- 题目3：基于Spring Boot的社区管理系统设计
要求：符合本科毕业论文题目风格，尽量不超过20字；如有副标题可单独标出。

# 参考文献建议
- 适合检索的中文关键词：社区管理系统、物业管理系统、Spring Boot、Vue、前后端分离、信息管理系统、权限控制、MyBatis-Plus、物业信息化、Web 管理系统
- 适合检索的英文关键词：community management system, property management system, Spring Boot, Vue.js, front-end and back-end separation, web information system, JWT authentication, role-based access control
- 建议参考的文献方向：
  - 物业管理信息化系统设计与实现
  - 基于 Spring Boot 的管理信息系统开发
  - 基于 Vue 的后台管理系统设计
  - 前后端分离架构在信息系统中的应用
  - 社区/物业管理业务流程数字化研究
- 外文文献建议方向：
  - property management information systems
  - residential community digital management
  - web-based management system architecture
  - JWT / RBAC in enterprise web systems
说明：这里只给检索方向和主题建议，不要伪造具体文献信息。

# 附录建议
- 适合放入附录的内容：数据库建表 SQL、核心接口清单、主要测试用例、系统运行截图、典型账号说明、部署步骤。
- 可作为附录的代码/SQL/接口说明：
  - `sql/property_db.sql`
  - `sql/project_demo_seed.sql`
  - 主要控制器接口路径清单
  - `application.yml` / `application-dev.yml` 中的关键配置项说明（注意脱敏）
- 是否适合附运行截图、测试数据、核心代码：适合；尤其适合附前端页面截图、接口测试结果截图、统计页面截图、核心控制器方法片段、测试假数据说明。

# 信息缺口
- 目前代码中无法确认、需要人工补充的信息：
  - 正式论文题目和最终项目命名口径。
  - 国内外研究现状与文献综述资料。
  - 文件上传业务是否曾存在但未提交；当前代码中未明确体现上传接口。
  - 自动填充字段的 `MetaObjectHandler` 实现，当前代码中未检索到。
  - 完整的部署环境说明（服务器配置、浏览器版本等）代码中未完全体现。
- 后续撰写论文前必须补齐的信息：
  - 论文中使用的系统名称统一口径。
  - 文献综述与参考文献来源。
  - 系统运行截图、核心业务截图、测试截图。
  - 若学校要求写“可行性分析”“经济可行性”“社会意义”等，需要结合实际背景补充文字。
- 哪些内容需要通过系统运行截图、答辩材料、开发文档补充：
  - 前端主要模块页面截图
  - 统计图表页面截图
  - 登录页和角色权限差异截图
  - 接口测试、页面测试运行截图
  - 系统架构图、ER 图、业务流程图
  - 若需论文中体现“开发过程问题与优化”，可结合 `项目落地说明.md` 和答辩材料补充说明
