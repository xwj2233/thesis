USE property_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM notice_read;
DELETE FROM complaint;
DELETE FROM fee_bill;
DELETE FROM visitor;
DELETE FROM parking;
DELETE FROM repair;
DELETE FROM notice;
DELETE FROM house;
DELETE FROM building;
DELETE FROM sys_user;
DELETE FROM fee_type;
DELETE FROM sys_role;

INSERT INTO sys_role (id, role_name, role_code, description, status, create_time) VALUES
(1, '管理员', 'ADMIN', 'system admin', 1, NOW()),
(2, '物业人员', 'STAFF', 'property staff', 1, NOW()),
(3, '业主', 'OWNER', 'house owner', 1, NOW());

INSERT INTO fee_type (id, type_name, type_code, unit_price, unit, description, status, create_time) VALUES
(1, '物业费', 'PROPERTY', 2.50, '平方米/月', 'property service fee', 1, NOW()),
(2, '水费', 'WATER', 4.00, '吨', 'water fee', 1, NOW()),
(3, '电费', 'ELECTRIC', 0.56, '度', 'electricity fee', 1, NOW()),
(4, '车位费', 'PARKING', 200.00, '月', 'parking rent fee', 1, NOW());

INSERT INTO sys_user (id, username, password, real_name, phone, email, gender, status, role_id, create_time, update_time, deleted) VALUES
(1, 'admin', '$2b$10$YrUh98Qtzs5CzSukJt4l5OPqUUSVrmwaS11NTpPPYfyXbGXL.L0z.', '系统管理员', '13800000001', 'admin@property.local', 1, 1, 1, NOW(), NOW(), 0),
(2, 'staff1', '$2b$10$48sWedj079qwZyzF5FLQB.Dl3vVziq.Wc5HLdxXUxzCJNNc4zWbk.', '维修主管', '13800000002', 'staff1@property.local', 1, 1, 2, NOW(), NOW(), 0),
(3, 'staff2', '$2b$10$48sWedj079qwZyzF5FLQB.Dl3vVziq.Wc5HLdxXUxzCJNNc4zWbk.', '客服专员', '13800000003', 'staff2@property.local', 0, 1, 2, NOW(), NOW(), 0),
(4, '1-101', '$2b$10$48sWedj079qwZyzF5FLQB.Dl3vVziq.Wc5HLdxXUxzCJNNc4zWbk.', '张一业主', '13800000011', 'owner101@property.local', 1, 1, 3, NOW(), NOW(), 0),
(5, '1-102', '$2b$10$48sWedj079qwZyzF5FLQB.Dl3vVziq.Wc5HLdxXUxzCJNNc4zWbk.', '李二业主', '13800000012', 'owner102@property.local', 0, 1, 3, NOW(), NOW(), 0),
(6, '2-201', '$2b$10$48sWedj079qwZyzF5FLQB.Dl3vVziq.Wc5HLdxXUxzCJNNc4zWbk.', '王三业主', '13800000013', 'owner201@property.local', 1, 1, 3, NOW(), NOW(), 0),
(7, '2-202', '$2b$10$48sWedj079qwZyzF5FLQB.Dl3vVziq.Wc5HLdxXUxzCJNNc4zWbk.', '赵四业主', '13800000014', 'owner202@property.local', 0, 1, 3, NOW(), NOW(), 0);

INSERT INTO building (id, building_name, building_code, total_floors, total_units, address, description, create_time, deleted) VALUES
(1, '1号楼', 'A01', 18, 2, '东区主入口北侧', '高层住宅楼', NOW(), 0),
(2, '2号楼', 'A02', 18, 2, '东区中心花园东侧', '高层住宅楼', NOW(), 0),
(3, '3号楼', 'B01', 11, 2, '西区停车场南侧', '小高层住宅楼', NOW(), 0);

INSERT INTO house (id, building_id, unit_number, room_number, floor, area, house_type, status, owner_id, owner_name, owner_phone, move_in_date, create_time, update_time, deleted) VALUES
(1, 1, '1单元', '101', 1, 89.50, '两室一厅', 1, 4, '张一业主', '13800000011', '2025-03-01', NOW(), NOW(), 0),
(2, 1, '1单元', '102', 1, 118.00, '三室两厅', 1, 5, '李二业主', '13800000012', '2025-04-15', NOW(), NOW(), 0),
(3, 2, '1单元', '201', 2, 92.30, '两室两厅', 1, 6, '王三业主', '13800000013', '2025-05-20', NOW(), NOW(), 0),
(4, 2, '1单元', '202', 2, 126.70, '三室两厅', 1, 7, '赵四业主', '13800000014', '2025-06-08', NOW(), NOW(), 0),
(5, 3, '1单元', '101', 1, 86.00, '两室一厅', 0, NULL, NULL, NULL, NULL, NOW(), NOW(), 0),
(6, 3, '1单元', '102', 1, 108.00, '三室一厅', 2, NULL, NULL, NULL, NULL, NOW(), NOW(), 0);

INSERT INTO notice (id, title, content, type, status, is_top, publish_time, publisher_id, view_count, create_time, update_time, deleted) VALUES
(1, '五一值班安排', '五一期间前台和维修正常值班，紧急情况请拨打值班电话。', 1, 1, 1, '2026-04-25 09:00:00', 1, 36, NOW(), NOW(), 0),
(2, '电动车充电规范', '请在指定区域充电，严禁楼道飞线充电。', 2, 1, 0, '2026-04-20 10:00:00', 1, 22, NOW(), NOW(), 0),
(3, '园区绿化修剪通知', '4月18日至4月20日进行绿化修剪，局部区域临时围挡。', 1, 1, 0, '2026-04-18 14:00:00', 3, 15, NOW(), NOW(), 0);

INSERT INTO repair (id, repair_no, user_id, house_id, type, title, description, images, status, handler_id, handle_time, complete_time, feedback, rating, rating_comment, timeout_hours, is_timeout, create_time, update_time, deleted) VALUES
(1, 'BX202604150001', 4, 1, 1, '厨房龙头漏水', '厨房冷水龙头持续滴水，需要维修。', NULL, 2, 2, '2026-04-15 09:30:00', '2026-04-15 14:00:00', '已更换阀芯并测试正常。', 5, '处理及时，结果很好。', 48, 0, NOW(), NOW(), 0),
(2, 'BX202604160001', 5, 2, 3, '楼道灯不亮', '1号楼1单元2层楼道灯不亮。', NULL, 1, 2, '2026-04-16 10:00:00', NULL, NULL, NULL, NULL, 48, 0, NOW(), NOW(), 0),
(3, 'BX202604170001', 6, 3, 4, '卫生间下水慢', '洗手池下水缓慢，疑似堵塞。', NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, 48, 0, NOW(), NOW(), 0);

INSERT INTO parking (id, parking_no, area, type, status, owner_id, price, rent_price, car_number, start_date, end_date, create_time, update_time, deleted) VALUES
(1, 'A-001', '东区地面', 1, 2, 4, 120000.00, 260.00, '闽A10001', '2025-03-01', NULL, NOW(), NOW(), 0),
(2, 'A-002', '东区地面', 1, 1, 5, 120000.00, 260.00, '闽A10002', '2026-01-01', '2026-12-31', NOW(), NOW(), 0),
(3, 'B-101', '地下车库', 2, 0, NULL, 180000.00, 380.00, NULL, NULL, NULL, NOW(), NOW(), 0),
(4, 'B-102', '地下车库', 2, 0, NULL, 180000.00, 380.00, NULL, NULL, NULL, NOW(), NOW(), 0);

INSERT INTO visitor (id, visitor_name, phone, id_card, car_number, visit_user_id, house_id, visit_reason, visit_time, leave_time, status, approve_status, register_id, create_time, update_time, deleted) VALUES
(1, '陈访客', '13900000021', '350101199001010011', NULL, 4, 1, '亲友来访', '2026-04-15 18:00:00', '2026-04-15 20:00:00', 2, 1, 3, NOW(), NOW(), 0),
(2, '刘快递', '13900000022', NULL, NULL, 5, 2, '快递上门', '2026-04-16 11:00:00', NULL, 1, 1, 3, NOW(), NOW(), 0),
(3, '孙师傅', '13900000023', '350101198812120022', '闽A20001', 6, 3, '家电安装', '2026-04-18 09:00:00', NULL, 0, 0, NULL, NOW(), NOW(), 0);

INSERT INTO fee_bill (id, bill_no, house_id, user_id, fee_type_id, bill_month, usage_amount, amount, paid_amount, status, pay_time, pay_method, due_date, create_time, update_time, deleted) VALUES
(1, 'FE202604150001', 1, 4, 1, '2026-04', NULL, 223.75, 223.75, 1, '2026-04-15 08:00:00', '微信', '2026-04-25', NOW(), NOW(), 0),
(2, 'FE202604150002', 2, 5, 1, '2026-04', NULL, 295.00, 100.00, 2, '2026-04-16 12:30:00', '支付宝', '2026-04-25', NOW(), NOW(), 0),
(3, 'FE202604150003', 3, 6, 2, '2026-04', 15.00, 60.00, 0.00, 0, NULL, NULL, '2026-04-25', NOW(), NOW(), 0),
(4, 'FE202604150004', 4, 7, 4, '2026-04', NULL, 200.00, 0.00, 0, NULL, NULL, '2026-04-25', NOW(), NOW(), 0);

INSERT INTO complaint (id, complaint_no, user_id, house_id, type, title, content, images, status, handler_id, handle_time, handle_result, complete_time, rating, rating_comment, create_time, update_time, deleted) VALUES
(1, 'TS202604150001', 4, 1, 2, '楼道保洁不到位', '1号楼1单元楼道地面有灰尘和纸屑，两天未清理。', NULL, 2, 3, '2026-04-15 10:00:00', '已安排保洁加密清扫频次。', '2026-04-15 16:00:00', 4, '问题已解决，希望保持。', NOW(), NOW(), 0),
(2, 'TS202604160001', 5, 2, 1, '夜间施工噪音', '昨晚22点后仍有装修噪音，影响休息。', NULL, 1, 3, '2026-04-16 09:20:00', '已联系装修住户，要求按规定施工。', NULL, NULL, NULL, NOW(), NOW(), 0),
(3, 'TS202604170001', 6, 3, 3, '公共设施维护建议', '建议儿童游乐区增加防滑地垫。', NULL, 0, NULL, NULL, NULL, NULL, NULL, NULL, NOW(), NOW(), 0);

INSERT INTO notice_read (id, notice_id, user_id, read_time) VALUES
(1, 1, 4, NOW()),
(2, 1, 5, NOW()),
(3, 2, 4, NOW()),
(4, 2, 6, NOW());

SET FOREIGN_KEY_CHECKS = 1;
