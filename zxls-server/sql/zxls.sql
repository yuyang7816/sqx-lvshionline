/*
 Navicat Premium Data Transfer

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80018
 Source Host           : localhost:3306
 Source Schema         : zxls

 Target Server Type    : MySQL
 Target Server Version : 80018
 File Encoding         : 65001

 Date: 09/11/2026 15:09:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for app
-- ----------------------------
DROP TABLE IF EXISTS `app`;
CREATE TABLE `app`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `android_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  `create_at` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `des` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  `ios_version` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `ios_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  `method` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `version` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = big5 COLLATE = big5_chinese_ci COMMENT = 'app升级' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of app
-- ----------------------------

-- ----------------------------
-- Table structure for appointment_change_log
-- ----------------------------
DROP TABLE IF EXISTS `appointment_change_log`;
CREATE TABLE `appointment_change_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `practitioner_id` bigint(20) NULL DEFAULT NULL COMMENT '咨询师ID',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `old_appoint_time` datetime(0) NULL DEFAULT NULL COMMENT '原预约时间',
  `new_appoint_time` datetime(0) NULL DEFAULT NULL COMMENT '新预约时间',
  `operator_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'practitioner/admin',
  `operator_user_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人用户ID',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约改期日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of appointment_change_log
-- ----------------------------

-- ----------------------------
-- Table structure for appointment_time
-- ----------------------------
DROP TABLE IF EXISTS `appointment_time`;
CREATE TABLE `appointment_time`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `consult_time` time(0) NULL DEFAULT NULL COMMENT '咨询时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约时间段' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of appointment_time
-- ----------------------------
INSERT INTO `appointment_time` VALUES (1, '09:00:00');
INSERT INTO `appointment_time` VALUES (2, '09:30:00');
INSERT INTO `appointment_time` VALUES (3, '10:00:00');
INSERT INTO `appointment_time` VALUES (4, '10:30:00');
INSERT INTO `appointment_time` VALUES (5, '11:00:00');
INSERT INTO `appointment_time` VALUES (6, '11:30:00');
INSERT INTO `appointment_time` VALUES (7, '12:00:00');
INSERT INTO `appointment_time` VALUES (8, '12:30:00');
INSERT INTO `appointment_time` VALUES (9, '13:00:00');
INSERT INTO `appointment_time` VALUES (10, '13:30:00');
INSERT INTO `appointment_time` VALUES (11, '14:00:00');
INSERT INTO `appointment_time` VALUES (12, '14:30:00');
INSERT INTO `appointment_time` VALUES (13, '15:00:00');
INSERT INTO `appointment_time` VALUES (14, '15:30:00');
INSERT INTO `appointment_time` VALUES (15, '16:00:00');
INSERT INTO `appointment_time` VALUES (16, '16:30:00');
INSERT INTO `appointment_time` VALUES (17, '17:00:00');
INSERT INTO `appointment_time` VALUES (18, '17:30:00');
INSERT INTO `appointment_time` VALUES (19, '18:00:00');
INSERT INTO `appointment_time` VALUES (20, '18:30:00');
INSERT INTO `appointment_time` VALUES (21, '19:00:00');
INSERT INTO `appointment_time` VALUES (22, '19:30:00');
INSERT INTO `appointment_time` VALUES (23, '20:00:00');
INSERT INTO `appointment_time` VALUES (24, '20:30:00');

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `image_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片地址',
  `classify` tinyint(4) NULL DEFAULT NULL COMMENT '分类：1首页轮播 2金刚区入口 3律师端工作台',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '跳转地址 ',
  `sort` int(11) NULL DEFAULT NULL COMMENT '顺序',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '描述',
  `state` int(11) NULL DEFAULT NULL COMMENT '状态1正常 2隐藏',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'banner' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (3, '法律咨询指南', 'https://tu.mianyazuju.com/2026/08/26/50f93fdc-0d2f-48ad-8342-b2f9d8cf7b81.png', 1, '/package/classification/classification?troubleId=1&name=婚姻家事', 1, '专业律师在线解答，跳转婚姻家事分类', 1, '2026-08-19 13:44:21', '2026-08-19 14:09:10');
INSERT INTO `banner` VALUES (4, '权益守护服务', 'https://tu.mianyazuju.com/2026/08/26/4e76a161-2e3f-4754-aa1a-97151f5ef564.png', 1, '/package/classification/classification?troubleId=2&name=合同债务', 2, '依法维护合法权益，跳转合同债务分类', 1, '2026-08-19 13:44:21', '2026-08-19 14:20:07');
INSERT INTO `banner` VALUES (5, '开通会员更省心', 'https://tu.mianyazuju.com/2026/08/26/e54c9494-59b2-4efc-97f1-9cfcb0eeecf3.png', 1, '/package/vip/vip', 3, '跳转会员中心', 1, '2026-08-19 13:44:21', '2026-08-19 14:16:06');
INSERT INTO `banner` VALUES (6, '律师工作台', 'https://tu.mianyazuju.com/2026/08/26/a209e5c7-46c2-4d69-897d-f537341ffda9.png', 3, '/package/appointment/list', 1, '互联网+法律服务，耐心为当事人排忧解难', 1, '2026-08-26 10:16:11', '2026-08-26 11:05:23');

-- ----------------------------
-- Table structure for chat_history
-- ----------------------------
DROP TABLE IF EXISTS `chat_history`;
CREATE TABLE `chat_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `room_id` bigint(20) NOT NULL COMMENT '会话id',
  `from_user_id` bigint(20) NOT NULL COMMENT '发送用户id',
  `to_user_id` bigint(20) NOT NULL COMMENT '接收用户id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息内容',
  `type` int(11) NULL DEFAULT NULL COMMENT '消息类型 1=文本 2=语音 3=图片 4=视频',
  `send_time` datetime(0) NOT NULL COMMENT '发送时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_history
-- ----------------------------

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` bigint(20) NOT NULL COMMENT '会话ID',
  `sender_user_id` bigint(20) NOT NULL COMMENT '发送者用户ID',
  `message_type` int(11) NOT NULL COMMENT '消息类型：1文本 2图片 3语音 4系统 5处方',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息内容',
  `extra_json` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展 JSON（处方卡片等）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会话消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------

-- ----------------------------
-- Table structure for chat_room
-- ----------------------------
DROP TABLE IF EXISTS `chat_room`;
CREATE TABLE `chat_room`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `order_id` bigint(20) NOT NULL COMMENT '订单id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师id',
  `practitioner_user_id` bigint(20) NOT NULL COMMENT '咨询师用户id',
  `status` int(11) NOT NULL COMMENT '会话状态 1=进行中 2=已结束',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_room
-- ----------------------------

-- ----------------------------
-- Table structure for chat_session
-- ----------------------------
DROP TABLE IF EXISTS `chat_session`;
CREATE TABLE `chat_session`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `order_id` bigint(20) NOT NULL COMMENT '关联订单ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `last_msg` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最后一条消息摘要',
  `last_time` datetime(0) NULL DEFAULT NULL COMMENT '最后消息时间',
  `user_hidden` tinyint(4) NOT NULL DEFAULT 0 COMMENT '用户侧软删：1已删',
  `practitioner_hidden` tinyint(4) NOT NULL DEFAULT 0 COMMENT '咨询师侧软删：1已删',
  `user_unread` int(11) NOT NULL DEFAULT 0 COMMENT '用户未读数',
  `practitioner_unread` int(11) NOT NULL DEFAULT 0 COMMENT '咨询师未读数',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_practitioner_id`(`practitioner_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_session
-- ----------------------------

-- ----------------------------
-- Table structure for consult_type
-- ----------------------------
DROP TABLE IF EXISTS `consult_type`;
CREATE TABLE `consult_type`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '唯一标识 text=图文 phone=电话',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '名称',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '默认价格',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '描述',
  `img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图标',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '咨询方式配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consult_type
-- ----------------------------
INSERT INTO `consult_type` VALUES (1, 'text', '图文咨询', 120.00, '图文咨询', 'https://tcxx.xianmaxiong.com/file/uploadPath/2026/01/05/73f595d5e080ab3084197e47762c6571.png', '2025-10-28 14:03:19', '2026-01-05 16:29:11');
INSERT INTO `consult_type` VALUES (2, 'phone', '电话咨询', 150.00, '电话咨询', 'https://tcxx.xianmaxiong.com/file/uploadPath/2026/01/05/5ed3ba8889a88ed53617a3654d3e6e9a.png', '2025-10-28 14:03:39', '2026-01-05 16:26:51');

-- ----------------------------
-- Table structure for consulting_profile
-- ----------------------------
DROP TABLE IF EXISTS `consulting_profile`;
CREATE TABLE `consulting_profile`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '档案ID',
  `user_id` bigint(20) NOT NULL COMMENT '所属用户ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '咨询人姓名',
  `sex` tinyint(4) NOT NULL COMMENT '性别',
  `age` int(11) NOT NULL COMMENT '年龄',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `relation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '与账号用户关系',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询人档案' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consulting_profile
-- ----------------------------

-- ----------------------------
-- Table structure for coupon
-- ----------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '优惠券名称',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券描述，如：满300减50',
  `pic` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券图片',
  `type` tinyint(4) NOT NULL DEFAULT 0 COMMENT '类型：0=满减券',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0=禁用，1=启用，-1=已过期',
  `amount` decimal(10, 2) NOT NULL COMMENT '面额（元）',
  `min_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '最低消费金额（满X可用）',
  `limit_count` int(11) NULL DEFAULT 0 COMMENT '发行总数量，0表示不限',
  `per_user_limit` int(11) NULL DEFAULT 1 COMMENT '每人限领张数',
  `expire_day` int(11) NULL DEFAULT NULL COMMENT '领取后有效天数',
  `issue_type` tinyint(4) NULL DEFAULT NULL COMMENT '领取方式：0=直接领取，1=注册赠送，2=积分兑换，3=活动赠送，4=邀请奖励，5=会员专享',
  `required_points` int(11) NULL DEFAULT NULL COMMENT '所需积分（仅当 issue_type=2 时有效）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coupon
-- ----------------------------

-- ----------------------------
-- Table structure for coupon_template
-- ----------------------------
DROP TABLE IF EXISTS `coupon_template`;
CREATE TABLE `coupon_template`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '券模板ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '优惠券名称',
  `amount` decimal(10, 2) NOT NULL COMMENT '面额',
  `threshold` decimal(10, 2) NOT NULL COMMENT '使用门槛金额',
  `consult_type` tinyint(4) NOT NULL DEFAULT 0 COMMENT '适用咨询类型：0全部 1图文 2电话',
  `vip_only` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否用户会员专属：0否 1是',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '优惠券说明',
  `use_rule` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '使用规则',
  `start_time` datetime(0) NOT NULL COMMENT '可领取/生效开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '可领取/生效结束时间',
  `total_stock` int(11) NOT NULL DEFAULT 0 COMMENT '总库存（可发放数量）',
  `received_count` int(11) NOT NULL DEFAULT 0 COMMENT '已发放数量',
  `per_user_limit` int(11) NOT NULL DEFAULT 1 COMMENT '每人限领数量',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status_time`(`status`, `start_time`, `end_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '优惠券模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coupon_template
-- ----------------------------

-- ----------------------------
-- Table structure for coupon_user
-- ----------------------------
DROP TABLE IF EXISTS `coupon_user`;
CREATE TABLE `coupon_user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户券ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `template_id` bigint(20) NOT NULL COMMENT '券模板ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '优惠券名称（发放时快照）',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态 couponStatus：0未使用 1已使用 2已过期',
  `locked_order_id` bigint(20) NULL DEFAULT NULL COMMENT '锁定订单ID（待付款占用）',
  `amount` decimal(10, 2) NOT NULL COMMENT '面额',
  `threshold` decimal(10, 2) NOT NULL COMMENT '使用门槛',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '说明',
  `use_rule` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '使用规则',
  `consult_type` tinyint(4) NOT NULL DEFAULT 0 COMMENT '适用咨询类型：0全部 1图文 2电话',
  `vip_only` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否用户会员专属（发放快照）：0否 1是',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '生效开始时间',
  `expire_time` datetime(0) NOT NULL COMMENT '过期时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_status`(`user_id`, `status`) USING BTREE,
  INDEX `idx_template_id`(`template_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coupon_user
-- ----------------------------

-- ----------------------------
-- Table structure for customer_service_config
-- ----------------------------
DROP TABLE IF EXISTS `customer_service_config`;
CREATE TABLE `customer_service_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客服电话',
  `wecom_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业微信客服链接',
  `wecom_corp_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业微信 corpId',
  `qrcode_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客服二维码图片地址',
  `online_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '在线服务时间说明',
  `type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '优先展示类型：1电话 2企微 3二维码',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客服配置（单行运营维护）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of customer_service_config
-- ----------------------------

-- ----------------------------
-- Table structure for evaluate
-- ----------------------------
DROP TABLE IF EXISTS `evaluate`;
CREATE TABLE `evaluate`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `user_id` bigint(20) NOT NULL COMMENT '评价用户ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `star` tinyint(4) NOT NULL COMMENT '评分 1-5',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评价标签',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评价内容',
  `consult_type` tinyint(4) NULL DEFAULT NULL COMMENT '咨询类型 1图文 2电话',
  `visible` tinyint(4) NOT NULL DEFAULT 1 COMMENT '是否展示：0隐藏 1展示',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_practitioner_id`(`practitioner_id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询评价' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluate
-- ----------------------------

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题/联系方式（前端兼容字段）',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `type` tinyint(4) NULL DEFAULT NULL COMMENT '反馈类型',
  `images` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址，逗号分隔',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '处理状态：0待处理 1已回复 2已关闭',
  `reply` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '运营回复',
  `handle_time` datetime(0) NULL DEFAULT NULL COMMENT '处理时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '意见反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of feedback
-- ----------------------------

-- ----------------------------
-- Table structure for help_article
-- ----------------------------
DROP TABLE IF EXISTS `help_article`;
CREATE TABLE `help_article`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '帮助文章ID（helpWordId）',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '正文富文本',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_status`(`category_id`, `status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 202 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帮助中心文章' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_article
-- ----------------------------
INSERT INTO `help_article` VALUES (101, 1, '如何修改个人信息？', '<p>进入「我的-个人信息」即可修改头像、昵称等。</p>', 1, 1, '2026-08-04 13:26:28', '2026-08-04 13:26:28');
INSERT INTO `help_article` VALUES (102, 1, '如何注销账号？', '<p>进入「设置-注销账号」提交申请，客服将在3个工作日内处理。</p>', 2, 1, '2026-08-04 13:26:28', '2026-08-04 13:26:28');
INSERT INTO `help_article` VALUES (201, 2, '如何取消订单？', '<p>待支付/待咨询订单可在订单详情中申请取消。</p>', 1, 1, '2026-08-04 13:26:28', '2026-08-04 13:26:28');

-- ----------------------------
-- Table structure for help_category
-- ----------------------------
DROP TABLE IF EXISTS `help_category`;
CREATE TABLE `help_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帮助中心分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_category
-- ----------------------------
INSERT INTO `help_category` VALUES (1, '账号相关', 1, 1, '2026-08-04 13:26:28', '2026-08-04 13:26:28');
INSERT INTO `help_category` VALUES (2, '订单咨询', 2, 1, '2026-08-04 13:26:28', '2026-08-04 13:26:28');

-- ----------------------------
-- Table structure for indent
-- ----------------------------
DROP TABLE IF EXISTS `indent`;
CREATE TABLE `indent`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单号',
  `client_request_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户端幂等键',
  `user_id` bigint(20) NOT NULL COMMENT '下单用户ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `consult_type` tinyint(4) NOT NULL COMMENT '咨询类型 1图文 2电话',
  `profile_id` bigint(20) NULL DEFAULT NULL COMMENT '咨询人档案ID',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问题描述',
  `images_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片 JSON 数组',
  `appoint_time` datetime(0) NULL DEFAULT NULL COMMENT '预约时间',
  `original_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价',
  `pay_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '实付金额',
  `pay_channel` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付渠道 wallet/wx/ali',
  `pay_trade_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易类型 JSAPI/H5/APP/NATIVE',
  `pay_trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道交易号',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付成功时间',
  `vip_discount_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '会员折扣金额',
  `coupon_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券抵扣金额',
  `coupon_id` bigint(20) NULL DEFAULT NULL COMMENT '优惠券ID',
  `order_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '订单状态 orderStatus',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '支付截止时间',
  `session_id` bigint(20) NULL DEFAULT NULL COMMENT '会话ID',
  `refund_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户退款申请原因',
  `refund_reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理端拒绝退款原因',
  `refund_from_status` tinyint(4) NULL DEFAULT NULL COMMENT '进入退款中前的订单状态',
  `refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商户退款单号',
  `refund_trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道退款单号',
  `refund_time` datetime(0) NULL DEFAULT NULL COMMENT '退款成功时间',
  `settlement_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0未结算 1已结算',
  `platform_commission` decimal(12, 2) NOT NULL COMMENT '平台抽成金额(实付×平台比例)',
  `practitioner_income` decimal(12, 2) NOT NULL COMMENT '咨询师收入(实付-平台抽成)',
  `first_commission` decimal(12, 2) NOT NULL COMMENT '一级分佣金额(预估/核对)',
  `second_commission` decimal(12, 2) NOT NULL COMMENT '二级分佣金额(预估/核对)',
  `admin_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理端运营备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  UNIQUE INDEX `uk_client_request_id`(`client_request_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_practitioner_id`(`practitioner_id`) USING BTREE,
  INDEX `idx_practitioner_appoint`(`practitioner_id`, `appoint_time`) USING BTREE,
  INDEX `idx_order_status`(`order_status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20022 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of indent
-- ----------------------------

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '消息内容',
  `image_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '图片URL，逗号分隔',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '跳转链接',
  `type` tinyint(4) NOT NULL COMMENT '消息类型: 1=系统消息, 2=用户消息',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '接收用户ID',
  `data_id` bigint(20) UNSIGNED NULL DEFAULT NULL COMMENT '关联数据ID（如服务ID、订单ID等）',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id_is_read`(`user_id`, `is_read`) USING BTREE COMMENT '用户消息状态查询索引',
  INDEX `idx_type_create_time`(`type`, `create_time`) USING BTREE COMMENT '按类型和时间查询索引',
  INDEX `idx_user_id_create_time`(`user_id`, `create_time`) USING BTREE COMMENT '用户消息时间线索引'
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '消息信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of messages
-- ----------------------------

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint(20) NOT NULL COMMENT '接收用户ID，0表示全员',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '系统通知' COMMENT '通知类型',
  `event_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务事件码',
  `data_id` bigint(20) NULL DEFAULT NULL COMMENT '关联业务ID',
  `url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转路径',
  `is_read` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_type`(`user_id`, `type`, `is_read`) USING BTREE,
  INDEX `idx_event_code`(`event_code`) USING BTREE,
  INDEX `idx_user_event`(`user_id`, `event_code`, `create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 64 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统通知' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------

-- ----------------------------
-- Table structure for notification_template
-- ----------------------------
DROP TABLE IF EXISTS `notification_template`;
CREATE TABLE `notification_template`  (
  `id` bigint(20) NOT NULL COMMENT 'id',
  `temp_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '模板编号',
  `bus_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '业务类型',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '模板名称',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '模板标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '模板内容',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `tri_temp_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '三方模板编号',
  `tri_temp_param` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '三方模板参数',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '通知消息模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notification_template
-- ----------------------------

-- ----------------------------
-- Table structure for oms_order
-- ----------------------------
DROP TABLE IF EXISTS `oms_order`;
CREATE TABLE `oms_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `practitioner_id` bigint(20) NULL DEFAULT NULL COMMENT '咨询师id',
  `archive_id` bigint(20) NOT NULL COMMENT '人物档案id',
  `coupon_id` bigint(20) NULL DEFAULT NULL COMMENT '优惠券id',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单编号',
  `total_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '订单总金额',
  `pay_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际支付金额',
  `coupon_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券抵扣金额',
  `status` int(11) NULL DEFAULT NULL COMMENT '订单状态：0=待付款 1=待咨询 2=咨询中 3=已完成',
  `province` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '省份/直辖市',
  `city` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '城市',
  `district` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '区',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '详细地址',
  `note` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单备注',
  `order_img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '历史报告或图片',
  `appointment_time` datetime(0) NOT NULL COMMENT '预约时间',
  `completion_time` datetime(0) NULL DEFAULT NULL COMMENT '完成时间',
  `consult_type_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '咨询方式code',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '提交时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of oms_order
-- ----------------------------

-- ----------------------------
-- Table structure for pay_details
-- ----------------------------
DROP TABLE IF EXISTS `pay_details`;
CREATE TABLE `pay_details`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '充值id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `platform` int(11) NULL DEFAULT NULL COMMENT '支付平台 1微信 2支付宝 3paypal 4stripe 5余额',
  `trade_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付类型 应用：APP 网页：WEB 小程序：JSAPI',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方平台支付流水号',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `business_type` tinyint(4) NULL DEFAULT NULL COMMENT '业务类型',
  `state` tinyint(4) NULL DEFAULT NULL COMMENT '0待支付 1支付成功 2失败',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `extend` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '扩展字段',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 212 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户支付详情' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_details
-- ----------------------------

-- ----------------------------
-- Table structure for pay_record
-- ----------------------------
DROP TABLE IF EXISTS `pay_record`;
CREATE TABLE `pay_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `detail_role` tinyint(4) NOT NULL DEFAULT 1 COMMENT '明细角色: 1用户明细 2咨询师明细',
  `biz_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'indent/vip/recharge',
  `biz_id` bigint(20) NULL DEFAULT NULL COMMENT '业务主键',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商户订单号',
  `refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商户退款单号',
  `channel` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'wallet/wx/ali',
  `trade_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易类型',
  `record_type` tinyint(4) NOT NULL COMMENT '1支付 2退款',
  `amount` decimal(10, 2) NOT NULL COMMENT '金额（元）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1处理中 2成功 3失败',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道流水号',
  `extra_data` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展JSON',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_order_no`(`order_no`) USING BTREE,
  INDEX `idx_biz`(`biz_type`, `biz_id`) USING BTREE,
  INDEX `idx_refund_no`(`refund_no`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '支付/退款明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_record
-- ----------------------------

-- ----------------------------
-- Table structure for practitioner
-- ----------------------------
DROP TABLE IF EXISTS `practitioner`;
CREATE TABLE `practitioner`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '咨询师ID',
  `user_id` bigint(20) NOT NULL COMMENT '关联用户ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `id_card` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `id_card_front_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证正面图',
  `id_card_back_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证反面图',
  `sex` tinyint(4) NULL DEFAULT NULL COMMENT '性别',
  `introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '个人简介',
  `audit_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '审核状态 0未申请 1审核中 2已通过 3已拒绝',
  `reject_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拒绝原因',
  `titles` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职称文案',
  `title_codes` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职称编码 JSON 数组',
  `certificate_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '证书图片 JSON 数组',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `graphic_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '图文咨询价格',
  `phone_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '电话咨询价格',
  `online_status` tinyint(4) NULL DEFAULT 0 COMMENT '在线状态 0离线 1在线',
  `shelf_status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：0下架 1上架',
  `sort_weight` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重，越大越靠前',
  `score` decimal(3, 1) NULL DEFAULT NULL COMMENT '评分',
  `service_count` int(11) NULL DEFAULT 0 COMMENT '服务人次',
  `work_years` int(11) NULL DEFAULT NULL COMMENT '从业年限',
  `city_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市编码',
  `city_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市名称',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_audit_status`(`audit_status`) USING BTREE,
  INDEX `idx_city_code`(`city_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询师' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of practitioner
-- ----------------------------

-- ----------------------------
-- Table structure for practitioner_consult
-- ----------------------------
DROP TABLE IF EXISTS `practitioner_consult`;
CREATE TABLE `practitioner_consult`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师id',
  `consult_type_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '咨询方式code',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `num` int(11) NULL DEFAULT NULL COMMENT '次数',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '咨询师咨询方式' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of practitioner_consult
-- ----------------------------
INSERT INTO `practitioner_consult` VALUES (1, 2, 'phone', 120.00, 1, 1, '2025-10-28 14:03:53', '2026-01-05 17:00:25');
INSERT INTO `practitioner_consult` VALUES (2, 2, 'text', 140.00, 2, 1, '2025-10-28 14:04:03', '2026-01-05 17:02:58');

-- ----------------------------
-- Table structure for practitioner_schedule_config
-- ----------------------------
DROP TABLE IF EXISTS `practitioner_schedule_config`;
CREATE TABLE `practitioner_schedule_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `work_start` time(0) NOT NULL DEFAULT '09:00:00' COMMENT '工作开始时间',
  `work_end` time(0) NOT NULL DEFAULT '21:00:00' COMMENT '工作结束时间',
  `slot_minutes` int(11) NOT NULL DEFAULT 30 COMMENT '时段粒度（分钟）',
  `rest_slots_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '休息/关闭时段 JSON：[{\"date\":\"2026-08-05\",\"times\":[\"10:30\"]}]',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1启用自定义 0使用系统默认',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_practitioner_id`(`practitioner_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询师排班配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of practitioner_schedule_config
-- ----------------------------

-- ----------------------------
-- Table structure for practitioner_trouble
-- ----------------------------
DROP TABLE IF EXISTS `practitioner_trouble`;
CREATE TABLE `practitioner_trouble`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `trouble_id` bigint(20) NOT NULL COMMENT '困扰ID',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_practitioner_id`(`practitioner_id`) USING BTREE,
  INDEX `idx_trouble_id`(`trouble_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 69 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询师擅长困扰' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of practitioner_trouble
-- ----------------------------

-- ----------------------------
-- Table structure for prescription
-- ----------------------------
DROP TABLE IF EXISTS `prescription`;
CREATE TABLE `prescription`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '处方ID',
  `order_id` bigint(20) NOT NULL COMMENT '关联订单ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '开方咨询师ID',
  `diagnosis` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '诊断',
  `medicines_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '药品 JSON 数组',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id`) USING BTREE,
  INDEX `idx_practitioner_id`(`practitioner_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询处方' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of prescription
-- ----------------------------

-- ----------------------------
-- Table structure for professional_title
-- ----------------------------
DROP TABLE IF EXISTS `professional_title`;
CREATE TABLE `professional_title`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `type_id` bigint(20) NULL DEFAULT NULL COMMENT '职称类型id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '职称' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of professional_title
-- ----------------------------
INSERT INTO `professional_title` VALUES (1, 1, '法律职业资格证书', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title` VALUES (2, 1, '律师执业证书', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title` VALUES (3, 2, '三级律师', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title` VALUES (4, 2, '一级律师', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title` VALUES (5, 2, '执业律师', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title` VALUES (6, 3, '其他证书', '2026-08-11 11:02:17', NULL);

-- ----------------------------
-- Table structure for professional_title_type
-- ----------------------------
DROP TABLE IF EXISTS `professional_title_type`;
CREATE TABLE `professional_title_type`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '职称类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of professional_title_type
-- ----------------------------
INSERT INTO `professional_title_type` VALUES (1, '执业资质', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title_type` VALUES (2, '律师执业等级', '2026-08-11 11:02:17', NULL);
INSERT INTO `professional_title_type` VALUES (3, '其他', '2026-08-11 11:02:17', NULL);

-- ----------------------------
-- Table structure for referral_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_commission`;
CREATE TABLE `referral_commission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_id` bigint(20) NULL DEFAULT NULL COMMENT '业务订单ID',
  `source_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '来源：1咨询订单 2会员订单',
  `level` tinyint(4) NULL DEFAULT NULL COMMENT '分佣层级：1一级 2二级',
  `rate` decimal(10, 4) NULL DEFAULT NULL COMMENT '佣金比例',
  `amount` decimal(12, 2) NOT NULL COMMENT '佣金金额',
  `type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '0提现 1订单佣金',
  `direction` tinyint(4) NULL DEFAULT 1 COMMENT '1收入 2支出',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易标题',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易描述',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_order`(`order_id`) USING BTREE,
  INDEX `idx_user_source_order`(`user_id`, `source_type`, `order_id`, `type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '佣金明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_commission
-- ----------------------------

-- ----------------------------
-- Table structure for referral_user_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_user_commission`;
CREATE TABLE `referral_user_commission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `commission` decimal(10, 2) NOT NULL COMMENT '佣金',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户佣金' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_user_commission
-- ----------------------------

-- ----------------------------
-- Table structure for region_city
-- ----------------------------
DROP TABLE IF EXISTS `region_city`;
CREATE TABLE `region_city`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `city_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '城市编码',
  `city_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '城市名称',
  `hot` tinyint(4) NULL DEFAULT 0 COMMENT '是否热门 0否 1是',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态 0停用 1启用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_city_code`(`city_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 356 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '城市列表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of region_city
-- ----------------------------
INSERT INTO `region_city` VALUES (1, '610100', '西安', 1, 1, 1);
INSERT INTO `region_city` VALUES (2, '110100', '北京', 1, 2, 1);
INSERT INTO `region_city` VALUES (3, '310100', '上海', 1, 3, 1);
INSERT INTO `region_city` VALUES (4, '440100', '广州', 0, 4, 1);
INSERT INTO `region_city` VALUES (5, '440300', '深圳', 0, 5, 1);
INSERT INTO `region_city` VALUES (6, '120100', '天津', 0, 10, 1);
INSERT INTO `region_city` VALUES (7, '500100', '重庆', 0, 11, 1);
INSERT INTO `region_city` VALUES (8, '130100', '石家庄', 0, 12, 1);
INSERT INTO `region_city` VALUES (9, '130200', '唐山', 0, 13, 1);
INSERT INTO `region_city` VALUES (10, '130300', '秦皇岛', 0, 14, 1);
INSERT INTO `region_city` VALUES (11, '130400', '邯郸', 0, 15, 1);
INSERT INTO `region_city` VALUES (12, '130500', '邢台', 0, 16, 1);
INSERT INTO `region_city` VALUES (13, '130600', '保定', 0, 17, 1);
INSERT INTO `region_city` VALUES (14, '130700', '张家口', 0, 18, 1);
INSERT INTO `region_city` VALUES (15, '130800', '承德', 0, 19, 1);
INSERT INTO `region_city` VALUES (16, '130900', '沧州', 0, 20, 1);
INSERT INTO `region_city` VALUES (17, '131000', '廊坊', 0, 21, 1);
INSERT INTO `region_city` VALUES (18, '131100', '衡水', 0, 22, 1);
INSERT INTO `region_city` VALUES (19, '140100', '太原', 0, 23, 1);
INSERT INTO `region_city` VALUES (20, '140200', '大同', 0, 24, 1);
INSERT INTO `region_city` VALUES (21, '140300', '阳泉', 0, 25, 1);
INSERT INTO `region_city` VALUES (22, '140400', '长治', 0, 26, 1);
INSERT INTO `region_city` VALUES (23, '140500', '晋城', 0, 27, 1);
INSERT INTO `region_city` VALUES (24, '140600', '朔州', 0, 28, 1);
INSERT INTO `region_city` VALUES (25, '140700', '晋中', 0, 29, 1);
INSERT INTO `region_city` VALUES (26, '140800', '运城', 0, 30, 1);
INSERT INTO `region_city` VALUES (27, '140900', '忻州', 0, 31, 1);
INSERT INTO `region_city` VALUES (28, '141000', '临汾', 0, 32, 1);
INSERT INTO `region_city` VALUES (29, '141100', '吕梁', 0, 33, 1);
INSERT INTO `region_city` VALUES (30, '150100', '呼和浩特', 0, 34, 1);
INSERT INTO `region_city` VALUES (31, '150200', '包头', 0, 35, 1);
INSERT INTO `region_city` VALUES (32, '150300', '乌海', 0, 36, 1);
INSERT INTO `region_city` VALUES (33, '150400', '赤峰', 0, 37, 1);
INSERT INTO `region_city` VALUES (34, '150500', '通辽', 0, 38, 1);
INSERT INTO `region_city` VALUES (35, '150600', '鄂尔多斯', 0, 39, 1);
INSERT INTO `region_city` VALUES (36, '150700', '呼伦贝尔', 0, 40, 1);
INSERT INTO `region_city` VALUES (37, '150800', '巴彦淖尔', 0, 41, 1);
INSERT INTO `region_city` VALUES (38, '150900', '乌兰察布', 0, 42, 1);
INSERT INTO `region_city` VALUES (39, '152200', '兴安盟', 0, 43, 1);
INSERT INTO `region_city` VALUES (40, '152500', '锡林郭勒盟', 0, 44, 1);
INSERT INTO `region_city` VALUES (41, '152900', '阿拉善盟', 0, 45, 1);
INSERT INTO `region_city` VALUES (42, '210100', '沈阳', 0, 46, 1);
INSERT INTO `region_city` VALUES (43, '210200', '大连', 0, 47, 1);
INSERT INTO `region_city` VALUES (44, '210300', '鞍山', 0, 48, 1);
INSERT INTO `region_city` VALUES (45, '210400', '抚顺', 0, 49, 1);
INSERT INTO `region_city` VALUES (46, '210500', '本溪', 0, 50, 1);
INSERT INTO `region_city` VALUES (47, '210600', '丹东', 0, 51, 1);
INSERT INTO `region_city` VALUES (48, '210700', '锦州', 0, 52, 1);
INSERT INTO `region_city` VALUES (49, '210800', '营口', 0, 53, 1);
INSERT INTO `region_city` VALUES (50, '210900', '阜新', 0, 54, 1);
INSERT INTO `region_city` VALUES (51, '211000', '辽阳', 0, 55, 1);
INSERT INTO `region_city` VALUES (52, '211100', '盘锦', 0, 56, 1);
INSERT INTO `region_city` VALUES (53, '211200', '铁岭', 0, 57, 1);
INSERT INTO `region_city` VALUES (54, '211300', '朝阳', 0, 58, 1);
INSERT INTO `region_city` VALUES (55, '211400', '葫芦岛', 0, 59, 1);
INSERT INTO `region_city` VALUES (56, '220100', '长春', 0, 60, 1);
INSERT INTO `region_city` VALUES (57, '220200', '吉林', 0, 61, 1);
INSERT INTO `region_city` VALUES (58, '220300', '四平', 0, 62, 1);
INSERT INTO `region_city` VALUES (59, '220400', '辽源', 0, 63, 1);
INSERT INTO `region_city` VALUES (60, '220500', '通化', 0, 64, 1);
INSERT INTO `region_city` VALUES (61, '220600', '白山', 0, 65, 1);
INSERT INTO `region_city` VALUES (62, '220700', '松原', 0, 66, 1);
INSERT INTO `region_city` VALUES (63, '220800', '白城', 0, 67, 1);
INSERT INTO `region_city` VALUES (64, '222400', '延边', 0, 68, 1);
INSERT INTO `region_city` VALUES (65, '230100', '哈尔滨', 0, 69, 1);
INSERT INTO `region_city` VALUES (66, '230200', '齐齐哈尔', 0, 70, 1);
INSERT INTO `region_city` VALUES (67, '230300', '鸡西', 0, 71, 1);
INSERT INTO `region_city` VALUES (68, '230400', '鹤岗', 0, 72, 1);
INSERT INTO `region_city` VALUES (69, '230500', '双鸭山', 0, 73, 1);
INSERT INTO `region_city` VALUES (70, '230600', '大庆', 0, 74, 1);
INSERT INTO `region_city` VALUES (71, '230700', '伊春', 0, 75, 1);
INSERT INTO `region_city` VALUES (72, '230800', '佳木斯', 0, 76, 1);
INSERT INTO `region_city` VALUES (73, '230900', '七台河', 0, 77, 1);
INSERT INTO `region_city` VALUES (74, '231000', '牡丹江', 0, 78, 1);
INSERT INTO `region_city` VALUES (75, '231100', '黑河', 0, 79, 1);
INSERT INTO `region_city` VALUES (76, '231200', '绥化', 0, 80, 1);
INSERT INTO `region_city` VALUES (77, '232700', '大兴安岭', 0, 81, 1);
INSERT INTO `region_city` VALUES (78, '320100', '南京', 0, 82, 1);
INSERT INTO `region_city` VALUES (79, '320200', '无锡', 0, 83, 1);
INSERT INTO `region_city` VALUES (80, '320300', '徐州', 0, 84, 1);
INSERT INTO `region_city` VALUES (81, '320400', '常州', 0, 85, 1);
INSERT INTO `region_city` VALUES (82, '320500', '苏州', 0, 86, 1);
INSERT INTO `region_city` VALUES (83, '320600', '南通', 0, 87, 1);
INSERT INTO `region_city` VALUES (84, '320700', '连云港', 0, 88, 1);
INSERT INTO `region_city` VALUES (85, '320800', '淮安', 0, 89, 1);
INSERT INTO `region_city` VALUES (86, '320900', '盐城', 0, 90, 1);
INSERT INTO `region_city` VALUES (87, '321000', '扬州', 0, 91, 1);
INSERT INTO `region_city` VALUES (88, '321100', '镇江', 0, 92, 1);
INSERT INTO `region_city` VALUES (89, '321200', '泰州', 0, 93, 1);
INSERT INTO `region_city` VALUES (90, '321300', '宿迁', 0, 94, 1);
INSERT INTO `region_city` VALUES (91, '330100', '杭州', 0, 95, 1);
INSERT INTO `region_city` VALUES (92, '330200', '宁波', 0, 96, 1);
INSERT INTO `region_city` VALUES (93, '330300', '温州', 0, 97, 1);
INSERT INTO `region_city` VALUES (94, '330400', '嘉兴', 0, 98, 1);
INSERT INTO `region_city` VALUES (95, '330500', '湖州', 0, 99, 1);
INSERT INTO `region_city` VALUES (96, '330600', '绍兴', 0, 100, 1);
INSERT INTO `region_city` VALUES (97, '330700', '金华', 0, 101, 1);
INSERT INTO `region_city` VALUES (98, '330800', '衢州', 0, 102, 1);
INSERT INTO `region_city` VALUES (99, '330900', '舟山', 0, 103, 1);
INSERT INTO `region_city` VALUES (100, '331000', '台州', 0, 104, 1);
INSERT INTO `region_city` VALUES (101, '331100', '丽水', 0, 105, 1);
INSERT INTO `region_city` VALUES (102, '340100', '合肥', 0, 106, 1);
INSERT INTO `region_city` VALUES (103, '340200', '芜湖', 0, 107, 1);
INSERT INTO `region_city` VALUES (104, '340300', '蚌埠', 0, 108, 1);
INSERT INTO `region_city` VALUES (105, '340400', '淮南', 0, 109, 1);
INSERT INTO `region_city` VALUES (106, '340500', '马鞍山', 0, 110, 1);
INSERT INTO `region_city` VALUES (107, '340600', '淮北', 0, 111, 1);
INSERT INTO `region_city` VALUES (108, '340700', '铜陵', 0, 112, 1);
INSERT INTO `region_city` VALUES (109, '340800', '安庆', 0, 113, 1);
INSERT INTO `region_city` VALUES (110, '341000', '黄山', 0, 114, 1);
INSERT INTO `region_city` VALUES (111, '341100', '滁州', 0, 115, 1);
INSERT INTO `region_city` VALUES (112, '341200', '阜阳', 0, 116, 1);
INSERT INTO `region_city` VALUES (113, '341300', '宿州', 0, 117, 1);
INSERT INTO `region_city` VALUES (114, '341500', '六安', 0, 118, 1);
INSERT INTO `region_city` VALUES (115, '341600', '亳州', 0, 119, 1);
INSERT INTO `region_city` VALUES (116, '341700', '池州', 0, 120, 1);
INSERT INTO `region_city` VALUES (117, '341800', '宣城', 0, 121, 1);
INSERT INTO `region_city` VALUES (118, '350100', '福州', 0, 122, 1);
INSERT INTO `region_city` VALUES (119, '350200', '厦门', 0, 123, 1);
INSERT INTO `region_city` VALUES (120, '350300', '莆田', 0, 124, 1);
INSERT INTO `region_city` VALUES (121, '350400', '三明', 0, 125, 1);
INSERT INTO `region_city` VALUES (122, '350500', '泉州', 0, 126, 1);
INSERT INTO `region_city` VALUES (123, '350600', '漳州', 0, 127, 1);
INSERT INTO `region_city` VALUES (124, '350700', '南平', 0, 128, 1);
INSERT INTO `region_city` VALUES (125, '350800', '龙岩', 0, 129, 1);
INSERT INTO `region_city` VALUES (126, '350900', '宁德', 0, 130, 1);
INSERT INTO `region_city` VALUES (127, '360100', '南昌', 0, 131, 1);
INSERT INTO `region_city` VALUES (128, '360200', '景德镇', 0, 132, 1);
INSERT INTO `region_city` VALUES (129, '360300', '萍乡', 0, 133, 1);
INSERT INTO `region_city` VALUES (130, '360400', '九江', 0, 134, 1);
INSERT INTO `region_city` VALUES (131, '360500', '新余', 0, 135, 1);
INSERT INTO `region_city` VALUES (132, '360600', '鹰潭', 0, 136, 1);
INSERT INTO `region_city` VALUES (133, '360700', '赣州', 0, 137, 1);
INSERT INTO `region_city` VALUES (134, '360800', '吉安', 0, 138, 1);
INSERT INTO `region_city` VALUES (135, '360900', '宜春', 0, 139, 1);
INSERT INTO `region_city` VALUES (136, '361000', '抚州', 0, 140, 1);
INSERT INTO `region_city` VALUES (137, '361100', '上饶', 0, 141, 1);
INSERT INTO `region_city` VALUES (138, '370100', '济南', 0, 142, 1);
INSERT INTO `region_city` VALUES (139, '370200', '青岛', 0, 143, 1);
INSERT INTO `region_city` VALUES (140, '370300', '淄博', 0, 144, 1);
INSERT INTO `region_city` VALUES (141, '370400', '枣庄', 0, 145, 1);
INSERT INTO `region_city` VALUES (142, '370500', '东营', 0, 146, 1);
INSERT INTO `region_city` VALUES (143, '370600', '烟台', 0, 147, 1);
INSERT INTO `region_city` VALUES (144, '370700', '潍坊', 0, 148, 1);
INSERT INTO `region_city` VALUES (145, '370800', '济宁', 0, 149, 1);
INSERT INTO `region_city` VALUES (146, '370900', '泰安', 0, 150, 1);
INSERT INTO `region_city` VALUES (147, '371000', '威海', 0, 151, 1);
INSERT INTO `region_city` VALUES (148, '371100', '日照', 0, 152, 1);
INSERT INTO `region_city` VALUES (149, '371300', '临沂', 0, 153, 1);
INSERT INTO `region_city` VALUES (150, '371400', '德州', 0, 154, 1);
INSERT INTO `region_city` VALUES (151, '371500', '聊城', 0, 155, 1);
INSERT INTO `region_city` VALUES (152, '371600', '滨州', 0, 156, 1);
INSERT INTO `region_city` VALUES (153, '371700', '菏泽', 0, 157, 1);
INSERT INTO `region_city` VALUES (154, '410100', '郑州', 0, 158, 1);
INSERT INTO `region_city` VALUES (155, '410200', '开封', 0, 159, 1);
INSERT INTO `region_city` VALUES (156, '410300', '洛阳', 0, 160, 1);
INSERT INTO `region_city` VALUES (157, '410400', '平顶山', 0, 161, 1);
INSERT INTO `region_city` VALUES (158, '410500', '安阳', 0, 162, 1);
INSERT INTO `region_city` VALUES (159, '410600', '鹤壁', 0, 163, 1);
INSERT INTO `region_city` VALUES (160, '410700', '新乡', 0, 164, 1);
INSERT INTO `region_city` VALUES (161, '410800', '焦作', 0, 165, 1);
INSERT INTO `region_city` VALUES (162, '410900', '濮阳', 0, 166, 1);
INSERT INTO `region_city` VALUES (163, '411000', '许昌', 0, 167, 1);
INSERT INTO `region_city` VALUES (164, '411100', '漯河', 0, 168, 1);
INSERT INTO `region_city` VALUES (165, '411200', '三门峡', 0, 169, 1);
INSERT INTO `region_city` VALUES (166, '411300', '南阳', 0, 170, 1);
INSERT INTO `region_city` VALUES (167, '411400', '商丘', 0, 171, 1);
INSERT INTO `region_city` VALUES (168, '411500', '信阳', 0, 172, 1);
INSERT INTO `region_city` VALUES (169, '411600', '周口', 0, 173, 1);
INSERT INTO `region_city` VALUES (170, '411700', '驻马店', 0, 174, 1);
INSERT INTO `region_city` VALUES (171, '419001', '济源', 0, 175, 1);
INSERT INTO `region_city` VALUES (172, '420100', '武汉', 0, 176, 1);
INSERT INTO `region_city` VALUES (173, '420200', '黄石', 0, 177, 1);
INSERT INTO `region_city` VALUES (174, '420300', '十堰', 0, 178, 1);
INSERT INTO `region_city` VALUES (175, '420500', '宜昌', 0, 179, 1);
INSERT INTO `region_city` VALUES (176, '420600', '襄阳', 0, 180, 1);
INSERT INTO `region_city` VALUES (177, '420700', '鄂州', 0, 181, 1);
INSERT INTO `region_city` VALUES (178, '420800', '荆门', 0, 182, 1);
INSERT INTO `region_city` VALUES (179, '420900', '孝感', 0, 183, 1);
INSERT INTO `region_city` VALUES (180, '421000', '荆州', 0, 184, 1);
INSERT INTO `region_city` VALUES (181, '421100', '黄冈', 0, 185, 1);
INSERT INTO `region_city` VALUES (182, '421200', '咸宁', 0, 186, 1);
INSERT INTO `region_city` VALUES (183, '421300', '随州', 0, 187, 1);
INSERT INTO `region_city` VALUES (184, '422800', '恩施', 0, 188, 1);
INSERT INTO `region_city` VALUES (185, '429004', '仙桃', 0, 189, 1);
INSERT INTO `region_city` VALUES (186, '429005', '潜江', 0, 190, 1);
INSERT INTO `region_city` VALUES (187, '429006', '天门', 0, 191, 1);
INSERT INTO `region_city` VALUES (188, '429021', '神农架', 0, 192, 1);
INSERT INTO `region_city` VALUES (189, '430100', '长沙', 0, 193, 1);
INSERT INTO `region_city` VALUES (190, '430200', '株洲', 0, 194, 1);
INSERT INTO `region_city` VALUES (191, '430300', '湘潭', 0, 195, 1);
INSERT INTO `region_city` VALUES (192, '430400', '衡阳', 0, 196, 1);
INSERT INTO `region_city` VALUES (193, '430500', '邵阳', 0, 197, 1);
INSERT INTO `region_city` VALUES (194, '430600', '岳阳', 0, 198, 1);
INSERT INTO `region_city` VALUES (195, '430700', '常德', 0, 199, 1);
INSERT INTO `region_city` VALUES (196, '430800', '张家界', 0, 200, 1);
INSERT INTO `region_city` VALUES (197, '430900', '益阳', 0, 201, 1);
INSERT INTO `region_city` VALUES (198, '431000', '郴州', 0, 202, 1);
INSERT INTO `region_city` VALUES (199, '431100', '永州', 0, 203, 1);
INSERT INTO `region_city` VALUES (200, '431200', '怀化', 0, 204, 1);
INSERT INTO `region_city` VALUES (201, '431300', '娄底', 0, 205, 1);
INSERT INTO `region_city` VALUES (202, '433100', '湘西', 0, 206, 1);
INSERT INTO `region_city` VALUES (203, '440200', '韶关', 0, 207, 1);
INSERT INTO `region_city` VALUES (204, '440400', '珠海', 0, 208, 1);
INSERT INTO `region_city` VALUES (205, '440500', '汕头', 0, 209, 1);
INSERT INTO `region_city` VALUES (206, '440600', '佛山', 0, 210, 1);
INSERT INTO `region_city` VALUES (207, '440700', '江门', 0, 211, 1);
INSERT INTO `region_city` VALUES (208, '440800', '湛江', 0, 212, 1);
INSERT INTO `region_city` VALUES (209, '440900', '茂名', 0, 213, 1);
INSERT INTO `region_city` VALUES (210, '441200', '肇庆', 0, 214, 1);
INSERT INTO `region_city` VALUES (211, '441300', '惠州', 0, 215, 1);
INSERT INTO `region_city` VALUES (212, '441400', '梅州', 0, 216, 1);
INSERT INTO `region_city` VALUES (213, '441500', '汕尾', 0, 217, 1);
INSERT INTO `region_city` VALUES (214, '441600', '河源', 0, 218, 1);
INSERT INTO `region_city` VALUES (215, '441700', '阳江', 0, 219, 1);
INSERT INTO `region_city` VALUES (216, '441800', '清远', 0, 220, 1);
INSERT INTO `region_city` VALUES (217, '441900', '东莞', 0, 221, 1);
INSERT INTO `region_city` VALUES (218, '442000', '中山', 0, 222, 1);
INSERT INTO `region_city` VALUES (219, '445100', '潮州', 0, 223, 1);
INSERT INTO `region_city` VALUES (220, '445200', '揭阳', 0, 224, 1);
INSERT INTO `region_city` VALUES (221, '445300', '云浮', 0, 225, 1);
INSERT INTO `region_city` VALUES (222, '450100', '南宁', 0, 226, 1);
INSERT INTO `region_city` VALUES (223, '450200', '柳州', 0, 227, 1);
INSERT INTO `region_city` VALUES (224, '450300', '桂林', 0, 228, 1);
INSERT INTO `region_city` VALUES (225, '450400', '梧州', 0, 229, 1);
INSERT INTO `region_city` VALUES (226, '450500', '北海', 0, 230, 1);
INSERT INTO `region_city` VALUES (227, '450600', '防城港', 0, 231, 1);
INSERT INTO `region_city` VALUES (228, '450700', '钦州', 0, 232, 1);
INSERT INTO `region_city` VALUES (229, '450800', '贵港', 0, 233, 1);
INSERT INTO `region_city` VALUES (230, '450900', '玉林', 0, 234, 1);
INSERT INTO `region_city` VALUES (231, '451000', '百色', 0, 235, 1);
INSERT INTO `region_city` VALUES (232, '451100', '贺州', 0, 236, 1);
INSERT INTO `region_city` VALUES (233, '451200', '河池', 0, 237, 1);
INSERT INTO `region_city` VALUES (234, '451300', '来宾', 0, 238, 1);
INSERT INTO `region_city` VALUES (235, '451400', '崇左', 0, 239, 1);
INSERT INTO `region_city` VALUES (236, '460100', '海口', 0, 240, 1);
INSERT INTO `region_city` VALUES (237, '460200', '三亚', 0, 241, 1);
INSERT INTO `region_city` VALUES (238, '460300', '三沙', 0, 242, 1);
INSERT INTO `region_city` VALUES (239, '460400', '儋州', 0, 243, 1);
INSERT INTO `region_city` VALUES (240, '510100', '成都', 0, 244, 1);
INSERT INTO `region_city` VALUES (241, '510300', '自贡', 0, 245, 1);
INSERT INTO `region_city` VALUES (242, '510400', '攀枝花', 0, 246, 1);
INSERT INTO `region_city` VALUES (243, '510500', '泸州', 0, 247, 1);
INSERT INTO `region_city` VALUES (244, '510600', '德阳', 0, 248, 1);
INSERT INTO `region_city` VALUES (245, '510700', '绵阳', 0, 249, 1);
INSERT INTO `region_city` VALUES (246, '510800', '广元', 0, 250, 1);
INSERT INTO `region_city` VALUES (247, '510900', '遂宁', 0, 251, 1);
INSERT INTO `region_city` VALUES (248, '511000', '内江', 0, 252, 1);
INSERT INTO `region_city` VALUES (249, '511100', '乐山', 0, 253, 1);
INSERT INTO `region_city` VALUES (250, '511300', '南充', 0, 254, 1);
INSERT INTO `region_city` VALUES (251, '511400', '眉山', 0, 255, 1);
INSERT INTO `region_city` VALUES (252, '511500', '宜宾', 0, 256, 1);
INSERT INTO `region_city` VALUES (253, '511600', '广安', 0, 257, 1);
INSERT INTO `region_city` VALUES (254, '511700', '达州', 0, 258, 1);
INSERT INTO `region_city` VALUES (255, '511800', '雅安', 0, 259, 1);
INSERT INTO `region_city` VALUES (256, '511900', '巴中', 0, 260, 1);
INSERT INTO `region_city` VALUES (257, '512000', '资阳', 0, 261, 1);
INSERT INTO `region_city` VALUES (258, '513200', '阿坝', 0, 262, 1);
INSERT INTO `region_city` VALUES (259, '513300', '甘孜', 0, 263, 1);
INSERT INTO `region_city` VALUES (260, '513400', '凉山', 0, 264, 1);
INSERT INTO `region_city` VALUES (261, '520100', '贵阳', 0, 265, 1);
INSERT INTO `region_city` VALUES (262, '520200', '六盘水', 0, 266, 1);
INSERT INTO `region_city` VALUES (263, '520300', '遵义', 0, 267, 1);
INSERT INTO `region_city` VALUES (264, '520400', '安顺', 0, 268, 1);
INSERT INTO `region_city` VALUES (265, '520500', '毕节', 0, 269, 1);
INSERT INTO `region_city` VALUES (266, '520600', '铜仁', 0, 270, 1);
INSERT INTO `region_city` VALUES (267, '522300', '黔西南', 0, 271, 1);
INSERT INTO `region_city` VALUES (268, '522600', '黔东南', 0, 272, 1);
INSERT INTO `region_city` VALUES (269, '522700', '黔南', 0, 273, 1);
INSERT INTO `region_city` VALUES (270, '530100', '昆明', 0, 274, 1);
INSERT INTO `region_city` VALUES (271, '530300', '曲靖', 0, 275, 1);
INSERT INTO `region_city` VALUES (272, '530400', '玉溪', 0, 276, 1);
INSERT INTO `region_city` VALUES (273, '530500', '保山', 0, 277, 1);
INSERT INTO `region_city` VALUES (274, '530600', '昭通', 0, 278, 1);
INSERT INTO `region_city` VALUES (275, '530700', '丽江', 0, 279, 1);
INSERT INTO `region_city` VALUES (276, '530800', '普洱', 0, 280, 1);
INSERT INTO `region_city` VALUES (277, '530900', '临沧', 0, 281, 1);
INSERT INTO `region_city` VALUES (278, '532300', '楚雄', 0, 282, 1);
INSERT INTO `region_city` VALUES (279, '532500', '红河', 0, 283, 1);
INSERT INTO `region_city` VALUES (280, '532600', '文山', 0, 284, 1);
INSERT INTO `region_city` VALUES (281, '532800', '西双版纳', 0, 285, 1);
INSERT INTO `region_city` VALUES (282, '532900', '大理', 0, 286, 1);
INSERT INTO `region_city` VALUES (283, '533100', '德宏', 0, 287, 1);
INSERT INTO `region_city` VALUES (284, '533300', '怒江', 0, 288, 1);
INSERT INTO `region_city` VALUES (285, '533400', '迪庆', 0, 289, 1);
INSERT INTO `region_city` VALUES (286, '540100', '拉萨', 0, 290, 1);
INSERT INTO `region_city` VALUES (287, '540200', '日喀则', 0, 291, 1);
INSERT INTO `region_city` VALUES (288, '540300', '昌都', 0, 292, 1);
INSERT INTO `region_city` VALUES (289, '540400', '林芝', 0, 293, 1);
INSERT INTO `region_city` VALUES (290, '540500', '山南', 0, 294, 1);
INSERT INTO `region_city` VALUES (291, '540600', '那曲', 0, 295, 1);
INSERT INTO `region_city` VALUES (292, '542500', '阿里', 0, 296, 1);
INSERT INTO `region_city` VALUES (293, '610200', '铜川', 0, 297, 1);
INSERT INTO `region_city` VALUES (294, '610300', '宝鸡', 0, 298, 1);
INSERT INTO `region_city` VALUES (295, '610400', '咸阳', 0, 299, 1);
INSERT INTO `region_city` VALUES (296, '610500', '渭南', 0, 300, 1);
INSERT INTO `region_city` VALUES (297, '610600', '延安', 0, 301, 1);
INSERT INTO `region_city` VALUES (298, '610700', '汉中', 0, 302, 1);
INSERT INTO `region_city` VALUES (299, '610800', '榆林', 0, 303, 1);
INSERT INTO `region_city` VALUES (300, '610900', '安康', 0, 304, 1);
INSERT INTO `region_city` VALUES (301, '611000', '商洛', 0, 305, 1);
INSERT INTO `region_city` VALUES (302, '620100', '兰州', 0, 306, 1);
INSERT INTO `region_city` VALUES (303, '620200', '嘉峪关', 0, 307, 1);
INSERT INTO `region_city` VALUES (304, '620300', '金昌', 0, 308, 1);
INSERT INTO `region_city` VALUES (305, '620400', '白银', 0, 309, 1);
INSERT INTO `region_city` VALUES (306, '620500', '天水', 0, 310, 1);
INSERT INTO `region_city` VALUES (307, '620600', '武威', 0, 311, 1);
INSERT INTO `region_city` VALUES (308, '620700', '张掖', 0, 312, 1);
INSERT INTO `region_city` VALUES (309, '620800', '平凉', 0, 313, 1);
INSERT INTO `region_city` VALUES (310, '620900', '酒泉', 0, 314, 1);
INSERT INTO `region_city` VALUES (311, '621000', '庆阳', 0, 315, 1);
INSERT INTO `region_city` VALUES (312, '621100', '定西', 0, 316, 1);
INSERT INTO `region_city` VALUES (313, '621200', '陇南', 0, 317, 1);
INSERT INTO `region_city` VALUES (314, '622900', '临夏', 0, 318, 1);
INSERT INTO `region_city` VALUES (315, '623000', '甘南', 0, 319, 1);
INSERT INTO `region_city` VALUES (316, '630100', '西宁', 0, 320, 1);
INSERT INTO `region_city` VALUES (317, '630200', '海东', 0, 321, 1);
INSERT INTO `region_city` VALUES (318, '632200', '海北', 0, 322, 1);
INSERT INTO `region_city` VALUES (319, '632300', '黄南', 0, 323, 1);
INSERT INTO `region_city` VALUES (320, '632500', '海南州', 0, 324, 1);
INSERT INTO `region_city` VALUES (321, '632600', '果洛', 0, 325, 1);
INSERT INTO `region_city` VALUES (322, '632700', '玉树', 0, 326, 1);
INSERT INTO `region_city` VALUES (323, '632800', '海西', 0, 327, 1);
INSERT INTO `region_city` VALUES (324, '640100', '银川', 0, 328, 1);
INSERT INTO `region_city` VALUES (325, '640200', '石嘴山', 0, 329, 1);
INSERT INTO `region_city` VALUES (326, '640300', '吴忠', 0, 330, 1);
INSERT INTO `region_city` VALUES (327, '640400', '固原', 0, 331, 1);
INSERT INTO `region_city` VALUES (328, '640500', '中卫', 0, 332, 1);
INSERT INTO `region_city` VALUES (329, '650100', '乌鲁木齐', 0, 333, 1);
INSERT INTO `region_city` VALUES (330, '650200', '克拉玛依', 0, 334, 1);
INSERT INTO `region_city` VALUES (331, '650400', '吐鲁番', 0, 335, 1);
INSERT INTO `region_city` VALUES (332, '650500', '哈密', 0, 336, 1);
INSERT INTO `region_city` VALUES (333, '652300', '昌吉', 0, 337, 1);
INSERT INTO `region_city` VALUES (334, '652700', '博尔塔拉', 0, 338, 1);
INSERT INTO `region_city` VALUES (335, '652800', '巴音郭楞', 0, 339, 1);
INSERT INTO `region_city` VALUES (336, '652900', '阿克苏', 0, 340, 1);
INSERT INTO `region_city` VALUES (337, '653000', '克孜勒苏', 0, 341, 1);
INSERT INTO `region_city` VALUES (338, '653100', '喀什', 0, 342, 1);
INSERT INTO `region_city` VALUES (339, '653200', '和田', 0, 343, 1);
INSERT INTO `region_city` VALUES (340, '654000', '伊犁', 0, 344, 1);
INSERT INTO `region_city` VALUES (341, '654200', '塔城', 0, 345, 1);
INSERT INTO `region_city` VALUES (342, '654300', '阿勒泰', 0, 346, 1);
INSERT INTO `region_city` VALUES (343, '659001', '石河子', 0, 347, 1);
INSERT INTO `region_city` VALUES (344, '659002', '阿拉尔', 0, 348, 1);
INSERT INTO `region_city` VALUES (345, '659003', '图木舒克', 0, 349, 1);
INSERT INTO `region_city` VALUES (346, '659004', '五家渠', 0, 350, 1);
INSERT INTO `region_city` VALUES (347, '659005', '北屯', 0, 351, 1);
INSERT INTO `region_city` VALUES (348, '659006', '铁门关', 0, 352, 1);
INSERT INTO `region_city` VALUES (349, '659007', '双河', 0, 353, 1);
INSERT INTO `region_city` VALUES (350, '659008', '可克达拉', 0, 354, 1);
INSERT INTO `region_city` VALUES (351, '659009', '昆玉', 0, 355, 1);
INSERT INTO `region_city` VALUES (352, '659010', '胡杨河', 0, 356, 1);
INSERT INTO `region_city` VALUES (353, '810000', '香港', 0, 357, 1);
INSERT INTO `region_city` VALUES (354, '820000', '澳门', 0, 358, 1);
INSERT INTO `region_city` VALUES (355, '710000', '台湾', 0, 359, 1);

-- ----------------------------
-- Table structure for report
-- ----------------------------
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '举报ID',
  `report_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报单号',
  `user_id` bigint(20) NOT NULL COMMENT '举报人用户ID',
  `target_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报目标类型：practitioner/user/indent',
  `target_id` bigint(20) NOT NULL COMMENT '举报目标业务ID',
  `reason_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '举报原因编码',
  `reason_text` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报原因说明',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '举报原因（兼容字段）',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '举报详细内容',
  `images` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '举证图片，逗号分隔',
  `videos` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '举证视频，逗号分隔',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '处理状态：0待处理 1已处理 2驳回',
  `handle_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理备注',
  `hidden` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否隐藏：0否 1申诉通过后隐藏',
  `appeal_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '申诉状态：0未申诉 1申诉中 2申诉通过 3申诉驳回',
  `appeal_content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申诉说明',
  `appeal_images` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申诉举证，逗号分隔',
  `appeal_time` datetime(0) NULL DEFAULT NULL COMMENT '申诉提交时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_report_no`(`report_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_target`(`target_type`, `target_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '举报' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of report
-- ----------------------------

-- ----------------------------
-- Table structure for schedule_slot
-- ----------------------------
DROP TABLE IF EXISTS `schedule_slot`;
CREATE TABLE `schedule_slot`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '时段ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `start_time` datetime(0) NOT NULL COMMENT '开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '结束时间',
  `locked_order_id` bigint(20) NULL DEFAULT NULL COMMENT '锁定订单ID（已预约）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_practitioner_start`(`practitioner_id`, `start_time`) USING BTREE,
  INDEX `idx_locked_order`(`locked_order_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '可约时段' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of schedule_slot
-- ----------------------------

-- ----------------------------
-- Table structure for sms_template
-- ----------------------------
DROP TABLE IF EXISTS `sms_template`;
CREATE TABLE `sms_template`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `biz_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务标识 例如: login register',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '模板内容',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '短信模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sms_template
-- ----------------------------
INSERT INTO `sms_template` VALUES (1, 'login', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:12:39', '2025-12-29 14:51:15');
INSERT INTO `sms_template` VALUES (2, 'register', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:13:21', '2025-12-29 14:51:18');
INSERT INTO `sms_template` VALUES (3, 'common', '【%s】您的验证码是%s。如非本人操作，请忽略本短信', '2025-07-09 13:14:02', '2025-12-29 14:51:20');

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha`  (
  `uuid` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'uuid',
  `code` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '验证码',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`uuid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_captcha
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `param_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'key',
  `param_value` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'value',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '状态   0：隐藏   1：显示',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `param_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
  `param_type_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型描述',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `param_key`(`param_key`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 115 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统配置信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'file_storage_type', 'ali', 1, '上传文件存储平台 local:本地 s3:s3云存储 ali: 阿里OSS', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (2, 'file_local_upload_path', '/upload', 1, '本地上传路径', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (3, 'sms_platform', '3', 1, '短信平台 1:腾讯云 2: 阿里云 3: 短信宝', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (4, 'sms_smsbao_username', NULL, 1, '短信宝用户名', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (5, 'sms_smsbao_password', NULL, 1, '短信宝密码', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (6, 'sms_ali_access_key', NULL, 1, '阿里云短信accessKeyId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (7, 'sms_ali_access_secret', NULL, 1, '阿里云短信accessSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (8, 'sys_server_name', '省钱兄', 1, '后台服务名称', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (9, 'sms_tencent_client_id', NULL, 1, '腾讯云短信clientId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (10, 'sms_tencent_client_secret', NULL, 1, '腾讯云短信clientSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (11, 'sys_h5_domain', NULL, 1, 'h5服务域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (12, 'sys_admin_domain', NULL, 1, '后台管理平台域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (18, 'pay_ali_appid', NULL, 1, '支付宝appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (19, 'pay_ali_public_key', NULL, 1, '支付宝公钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (20, 'pay_ali_private_key', NULL, 1, '支付宝商户秘钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (28, 'sys_wechat_app_appid', NULL, 1, '微信APPappId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (29, 'pay_wechat_mch_key', NULL, 1, '微信商户key', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (30, 'pay_wechat_mch_id', NULL, 1, '微信商户号mchId', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (31, 'sys_wechat_h5_appid', NULL, 1, '微信公众号appId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (32, 'sys_wechat_jsapi_appid', NULL, 1, '微信小程序appId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (33, 'mail_host', NULL, 1, '邮箱服务器地址', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (34, 'mail_send_mail', NULL, 1, '发送信息邮箱', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (35, 'mail_port', NULL, 1, '邮箱端口号', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (36, 'mail_auth_code', NULL, 1, '邮箱授权码', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (39, 'file_bt_endpoint', NULL, 1, '宝塔上传地址', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (41, 'sys_domain', NULL, 1, '域名', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (50, 'file_endpoint', NULL, 1, '第三方文件存储endpoint', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (51, 'file_bucket', NULL, 1, '第三方文件存储bucket', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (52, 'file_ali_oss_accessKeyId', NULL, 1, '阿里oss accessKeyId', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (53, 'file_ali_oss_secretAccessKey', NULL, 1, '阿里oss secretAccessKey', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (54, 'pay_ali_app_cert_path', NULL, 1, '支付宝应用公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (59, 'pay_ali_alipay_public_cert_path', NULL, 1, '支付宝公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (60, 'pay_ali_root_cert_path', NULL, 1, '支付宝根证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (61, 'pay_ali_mode', '1', 1, '支付宝支付模式 1: 普通公钥模式 2: 证书模式', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (62, 'pay_ali_sandbox', '2', 1, '支付宝是否开启沙箱模式 1: 是 2: 否', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (63, 'map_platform', 'tianditu', 1, '地图平台 tencent: 腾讯地图 tianditu：天地图 google：谷歌地图 amap: 高德地图', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (65, 'map_tianditu_key', NULL, 1, '天地图key', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (66, 'map_tencent_key', NULL, 1, '腾讯地图key', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (68, 'biz_withdraw_max_amount', '1000', 1, '最大提现金额', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (69, 'biz_withdraw_min_amount', '1', 1, '最小提现金额', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (70, 'biz_referral_commission_rate', '0.1', 1, '佣金比例', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (71, 'biz_withdraw_rate', '0.1', 1, '提现手续费', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (72, 'biz_order_timeout', '30', 1, '订单超时取消时间（分钟）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (73, 'biz_order_refund', '1', 1, '律师超时未接单时间（天）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (74, 'file_cdn_domain', NULL, 1, '阿里osscdn域名', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (75, 'biz_platform_commission_rate', '0.10', 1, '平台佣金比例（律师结算扣佣）', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (76, 'sys_withdraw_min', '10', 1, '最低提现金额（元）', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (77, 'sys_withdraw_max', '5000', 1, '最高提现金额（元）', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (78, 'sys_withdraw_rate', '0.01', 1, '提现手续费率', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (79, 'sys_wx_key_path', NULL, 1, '微信商户支付路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (80, 'app_practitioner_service_agreement', '<h2 style=\"text-align:center;\">在线律师平台服务协议</h2><p>欢迎您入驻本在线律师平台成为律师。请您在提交入驻申请前仔细阅读并充分理解本协议全部内容。您勾选“我已阅读并接受”并提交申请，即视为您已同意本协议。</p><h3>一、服务说明</h3><p>1. 本平台为委托人与律师提供咨询撮合、订单、沟通及相关配套服务。</p><p>2. 律师应具备相应专业能力与资质，并对所提供咨询服务的真实性、合法性与专业性负责。</p><h3>二、入驻与审核</h3><p>1. 您应如实填写个人资料、上传身份证件与资质证书，保证材料真实、有效、清晰可辨。</p><p>2. 平台有权对入驻申请进行审核；审核结果以平台通知为准。审核未通过的，您可按要求补充材料后再次申请。</p><p>3. 若发现虚假材料、冒用资质或其他违规行为，平台有权拒绝、暂停或终止合作，并保留追责权利。</p><h3>三、律师义务</h3><p>1. 遵守国家法律法规及行业伦理规范，尊重委托人隐私，不得泄露咨询过程中获知的个人信息与咨询内容。</p><p>2. 按约定及时响应订单、按时履约，不得无故爽约、拖延或诱导线下私下交易。</p><p>3. 不得发布违法、虚假、误导性信息，不得进行超出自身资质范围的诊断或治疗承诺。</p><h3>四、费用与结算</h3><p>1. 咨询服务价格由您在平台规则范围内设置，实际成交价以订单展示为准。</p><p>2. 平台可按照公示规则收取技术服务费/佣金，结算周期与提现规则以平台说明为准。</p><h3>五、责任与免责</h3><p>1. 咨询服务效果受个体差异等多种因素影响，平台不对咨询效果作任何保证。</p><p>2. 因不可抗力、网络故障、第三方服务异常等导致的服务中断或延迟，平台在法律允许范围内免责。</p><h3>六、协议变更与终止</h3><p>1. 平台可根据业务需要修订本协议，修订后通过平台公示或以其他合理方式通知。</p><p>2. 您可申请退出合作；存在未完成订单或纠纷的，应处理完毕后方可退出。</p><h3>七、其他</h3><p>本协议未尽事宜，适用平台其他规则及国家相关法律法规。如有争议，双方应协商解决；协商不成的，提交平台运营主体所在地有管辖权的人民法院诉讼解决。</p>', 1, '在线律师平台服务协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (81, 'biz_graphic_price_min', '9.90', 1, '图文咨询最低价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (82, 'biz_graphic_price_max', '999.00', 1, '图文咨询最高价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (83, 'biz_phone_price_min', '29.00', 1, '电话咨询最低价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (84, 'biz_phone_price_max', '1999.00', 1, '电话咨询最高价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (86, 'sys_user_ma_secret', NULL, 1, '微信小程序秘钥', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (87, 'sys_wechat_h5_secret', NULL, 1, '微信公众号秘钥', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (88, 'biz_customer_service_type', '1', 1, '客服展示类型：1电话 2客服微信码 3企业微信码', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (89, 'biz_customer_service_phone', NULL, 1, '客服电话（type=1）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (90, 'biz_customer_service_wx_qrcode', NULL, 1, '客服微信码图片地址（type=2）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (91, 'biz_customer_service_wecom_qrcode', NULL, 1, '企业微信码图片地址（type=3）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (92, 'biz_wx_ma_subscribe_template_id', NULL, 1, '微信小程序通用订阅消息模板 ID（thing1/thing2）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (93, 'biz_vip_brand_icon', 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/e89fd58e7f53389a1b990ca335d876e8.png', 1, 'VIP 品牌皇冠图标', 'vip', '会员配置');
INSERT INTO `sys_config` VALUES (94, 'biz_vip_badge_icon', 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/83fbf1548e242a80bf5170b65d051736.png', 1, '用户端 VIP 角标', 'vip', '会员配置');
INSERT INTO `sys_config` VALUES (95, 'biz_vip_card_bg', 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/de79542a998f48c02f02f02542a44e52.png', 1, 'VIP 卡片背景', 'vip', '会员配置');
INSERT INTO `sys_config` VALUES (96, 'official_invitation_code', '888888', 1, '官方邀请码', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (98, 'app_user_service_agreement', '<h2 style=\"text-align:center;\">用户服务协议</h2><p>欢迎使用本在线律师平台。请您在注册、登录或使用服务前仔细阅读本协议。</p><h3>一、服务内容</h3><p>本平台为委托人提供律师检索、预约下单、在线沟通及相关配套服务。</p><h3>二、账号使用</h3><p>您应妥善保管账号与验证信息，并对账号下的行为负责。不得将账号转让、出借或用于违法用途。</p><h3>三、咨询须知</h3><p>平台提供信息撮合与技术服务，不替代医疗机构诊疗。如遇紧急危机情况，请立即拨打当地紧急求助电话或前往医疗机构。</p><h3>四、费用与退款</h3><p>具体价格、优惠与退款规则以订单页及平台公示规则为准。</p><h3>五、其他</h3><p>本协议未尽事宜，适用平台其他规则及国家相关法律法规。</p>', 1, '用户服务协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (99, 'app_user_payment_agreement', '<h2 style=\"text-align:center;\">用户支付协议</h2><p>您在本平台完成支付时，即视为同意本支付协议。</p><h3>一、支付方式</h3><p>平台支持微信、支付宝等第三方支付渠道，具体以页面展示为准。</p><h3>二、订单与到账</h3><p>支付成功以第三方支付结果及平台订单状态为准；如遇扣款成功但订单未更新，请联系客服处理。</p><h3>三、退款</h3><p>符合退款条件的订单，款项将按原支付路径退回，到账时间以支付渠道规则为准。</p>', 1, '用户支付协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (100, 'app_member_service_agreement', '<h2 style=\"text-align:center;\">会员服务协议</h2><p>开通会员即表示您同意本协议及会员权益说明。</p><h3>一、权益内容</h3><p>会员可享受平台公示的折扣、追问等权益，具体以会员页展示为准。</p><h3>二、有效期</h3><p>会员有效期自开通成功起计算，到期后权益自动失效，已享优惠不予追溯。</p><h3>三、变更与终止</h3><p>平台可根据业务需要调整会员权益，并将通过合理方式告知。</p>', 1, '会员服务协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (101, 'app_member_cancel_agreement', '<h2 style=\"text-align:center;\">会员注销协议</h2><p>会员到期或主动取消后，相关专属权益同步失效。已支付费用是否退还，以购买时公示规则为准。</p>', 1, '会员注销协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (102, 'app_privacy_policy', '<h2 style=\"text-align:center;\">隐私权政策</h2><p>我们重视您的个人隐私与咨询信息安全。</p><h3>一、信息收集</h3><p>为提供服务，我们可能收集手机号、昵称、订单与咨询必要信息。</p><h3>二、信息使用</h3><p>信息仅用于身份验证、订单履约、客服沟通与安全保障，不会出售给无关第三方。</p><h3>三、信息保护</h3><p>我们采取合理的技术与管理措施保护您的信息安全。</p>', 1, '隐私权政策', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (103, 'app_informed_consent', '<h2 style=\"text-align:center;\">知情同意书</h2><p>在线律师是专业助人过程。您理解并同意：</p><p>1. 咨询效果因人而异，不保证特定结果；</p><p>2. 您将尽量如实描述法律问题，以便律师提供帮助；</p><p>3. 如出现自伤/伤人等紧急风险，请立即寻求线下紧急援助；</p><p>4. 咨询内容在法律允许范围内予以保密。</p>', 1, '知情同意书', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (104, 'app_user_cancel_agreement', '<h2 style=\"text-align:center;\">用户注销协议</h2><p>您申请注销在线律师平台账号后：</p><p>1. 将无法继续登录本平台；</p><p>2. 账号内个人信息、订单与咨询记录将按规则清理或匿名化；</p><p>3. 未完成的订单、纠纷需处理完毕后方可完成注销；</p><p>4. 注销后相关权益视为放弃且无法恢复。</p>', 1, '用户注销协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (105, 'app_about_content', '<h2 style=\"text-align:center;\">关于我们</h2><p>在线律师平台致力于为委托人提供安心、专业、便捷的在线律师服务。</p><p>我们连接经过资质审核的律师，帮助您专业法律、守护权益。</p><p>如需帮助，请通过「帮助中心」或「意见反馈」联系我们。</p>', 1, '关于我们', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (106, 'first_commission', '0.1', 1, '一级分佣比例', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (107, 'second_commission', '0.05', 1, '二级分佣比例', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (108, 'invite_friends_cover', 'https://tu.mianyazuju.com/2026/08/26/37ed2817-fd18-41db-9187-324954e0909b.png', 1, '邀请背景图', 'image', '图片配置');
INSERT INTO `sys_config` VALUES (109, 'sys_user_ma_appid', NULL, 1, '用户端微信小程序appid', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (110, 'biz_indent_pay_expire_minutes', '30', 1, '咨询订单待支付超时取消（分钟）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (111, 'biz_vip_pay_expire_minutes', '30', 1, '会员订单待支付超时取消（分钟）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (112, 'biz_vip_expire_soon_days', '3', 1, '会员临期提醒提前天数', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (113, 'biz_coupon_expire_soon_days', '3', 1, '优惠券临期提醒提前天数', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (114, 'biz_referral_rule_desc', '这里是分销规则', 1, '分销规则', 'sys', '系统配置');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典名称',
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典类型',
  `code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典码',
  `value` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典值',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `del_flag` int(11) NULL DEFAULT 0 COMMENT '删除标记  -1：已删除  0：正常',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `type`(`type`, `code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '数据字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, '评价标签', '评价标签', 'tag_01', '耐心专业', 1, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (2, '评价标签', '评价标签', 'tag_02', '回复及时', 2, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (3, '评价标签', '评价标签', 'tag_03', '解答清晰', 3, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (4, '评价标签', '评价标签', 'tag_04', '态度友好', 4, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (5, '评价标签', '评价标签', 'tag_05', '帮助很大', 5, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (6, '评价标签', '评价标签', 'tag_06', '经验丰富', 6, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (7, '评价标签', '评价标签', 'tag_07', '沟通顺畅', 7, '运营配置种子', 0);
INSERT INTO `sys_dict` VALUES (8, '评价标签', '评价标签', 'tag_08', '建议实用', 8, '运营配置种子', 0);

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户操作',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求参数',
  `time` bigint(20) NOT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 130 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单URL',
  `perms` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int(11) NULL DEFAULT NULL COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(11) NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 460 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单管理' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (2, 0, '管理员列表', 'user', NULL, 1, 'User', 21);
INSERT INTO `sys_menu` VALUES (3, 0, '角色管理', 'role', NULL, 1, 'UserFilled', 22);
INSERT INTO `sys_menu` VALUES (4, 0, '菜单管理', 'menu', NULL, 1, 'Setting', 23);
INSERT INTO `sys_menu` VALUES (15, 2, '查看', NULL, 'sys:user:list,sys:user:info', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (16, 2, '新增', NULL, 'sys:user:save,sys:role:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (17, 2, '修改', NULL, 'sys:user:update,sys:role:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (18, 2, '删除', NULL, 'sys:user:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (19, 3, '查看', NULL, 'sys:role:list,sys:role:info', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (20, 3, '新增', NULL, 'sys:role:save,sys:menu:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (21, 3, '修改', NULL, 'sys:role:update,sys:menu:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (22, 3, '删除', NULL, 'sys:role:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (23, 4, '查看', NULL, 'sys:menu:list,sys:menu:info', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (24, 4, '新增', NULL, 'sys:menu:save,sys:menu:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (25, 4, '修改', NULL, 'sys:menu:update,sys:menu:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (26, 4, '删除', NULL, 'sys:menu:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (39, 0, '系统配置', 'allocationList', '', 1, 'Tools', 20);
INSERT INTO `sys_menu` VALUES (82, 39, '查看', '', 'allocationList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (83, 39, '修改', '', 'allocationList:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (350, 0, '用户中心', 'userList', NULL, 1, 'Avatar', 2);
INSERT INTO `sys_menu` VALUES (351, 350, '查看', NULL, 'userList:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (352, 350, '修改', NULL, 'userList:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (353, 350, '删除', NULL, 'userList:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (354, 0, '首页装修', 'bannerList', NULL, 1, 'Cpu', 3);
INSERT INTO `sys_menu` VALUES (355, 354, '查看', NULL, 'bannerList:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (356, 354, '添加', NULL, 'bannerList:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (357, 354, '修改', NULL, 'bannerList:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (358, 354, '删除', NULL, 'bannerList:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (359, 0, '消息中心', 'message', NULL, 1, 'ChatLineSquare', 4);
INSERT INTO `sys_menu` VALUES (360, 359, '查看', NULL, 'message:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (361, 0, '会员配置', 'coupon', NULL, 1, 'Medal', 5);
INSERT INTO `sys_menu` VALUES (362, 361, '查看', NULL, 'coupon:list', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (363, 361, '添加', NULL, 'coupon:add', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (364, 361, '修改', NULL, 'coupon:update', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (365, 361, '删除', NULL, 'coupon:delete', 2, NULL, NULL);
INSERT INTO `sys_menu` VALUES (366, 0, '律师管理', 'shopsList', NULL, 1, 'Files', 6);
INSERT INTO `sys_menu` VALUES (367, 366, '查看', NULL, 'shopsList:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (368, 366, '添加', NULL, 'shopsList:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (369, 366, '修改', NULL, 'shopsList:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (370, 366, '删除', NULL, 'shopsList:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (371, 366, '审核', NULL, 'shopsList:shenhe', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (372, 418, '法律分类配置', 'classifyAdmin', NULL, 1, 'CollectionTag', 1);
INSERT INTO `sys_menu` VALUES (373, 372, '查看', NULL, 'classifyAdmin:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (374, 372, '添加', NULL, 'classifyAdmin:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (375, 372, '修改', NULL, 'classifyAdmin:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (376, 372, '删除', NULL, 'classifyAdmin:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (377, 0, '会员特权', 'vipPrivilege', NULL, 1, 'Box', 5);
INSERT INTO `sys_menu` VALUES (378, 377, '查看', NULL, 'vipPrivilege:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (379, 377, '添加', NULL, 'vipPrivilege:add', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (380, 377, '修改', NULL, 'vipPrivilege:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (381, 377, '删除', NULL, 'vipPrivilege:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (382, 0, '聊天会话', 'comment', NULL, 1, 'ChatLineRound', 8);
INSERT INTO `sys_menu` VALUES (383, 382, '查看', NULL, 'comment:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (384, 382, '删除', NULL, 'comment:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (385, 0, '评论管理', 'commentList', NULL, 1, 'ChatDotSquare', 9);
INSERT INTO `sys_menu` VALUES (386, 385, '查看', NULL, 'commentList:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (387, 385, '删除', NULL, 'commentList:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (388, 0, '优惠券管理', 'couponYhq', NULL, 1, 'CreditCard', 10);
INSERT INTO `sys_menu` VALUES (389, 388, '查看', NULL, 'couponYhq:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (390, 388, '添加', NULL, 'couponYhq:add', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (391, 388, '修改', NULL, 'couponYhq:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (392, 388, '删除', NULL, 'couponYhq:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (393, 388, '赠送', NULL, 'couponYhq:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (394, 0, '优惠券领取记录', 'couponuser', NULL, 1, 'Ticket', 11);
INSERT INTO `sys_menu` VALUES (395, 394, '查看', NULL, 'couponuser:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (396, 0, '订单中心', 'orderCenter', NULL, 1, 'Memo', 2);
INSERT INTO `sys_menu` VALUES (397, 396, '查看', NULL, 'orderCenter:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (398, 0, '入驻申请', 'autonym', NULL, 1, 'Checked', 3);
INSERT INTO `sys_menu` VALUES (399, 398, '查看', NULL, 'autonym:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (400, 398, '审核', NULL, 'autonym:shenhe', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (401, 398, '修改', NULL, 'autonym:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (402, 398, '删除', NULL, 'autonym:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (403, 0, '数据中心', 'home', NULL, 1, 'School', 1);
INSERT INTO `sys_menu` VALUES (404, 403, '查看', NULL, 'home:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (405, 0, '帮助中心', 'materialLink', NULL, 1, 'Coin', 12);
INSERT INTO `sys_menu` VALUES (406, 405, '查看', NULL, 'materialLink:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (407, 405, '添加', NULL, 'materialLink:add', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (408, 405, '修改', NULL, 'materialLink:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (409, 405, '删除', NULL, 'materialLink:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (410, 0, '人物档案管理', 'shopAdmin', NULL, 1, 'Briefcase', 6);
INSERT INTO `sys_menu` VALUES (411, 410, '查看', NULL, 'shopAdmin:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (412, 410, '添加', NULL, 'shopAdmin:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (413, 410, '修改', NULL, 'shopAdmin:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (414, 410, '删除', NULL, 'shopAdmin:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (415, 0, '财务中心', 'financeList', NULL, 1, 'Money', 2);
INSERT INTO `sys_menu` VALUES (416, 415, '查看', NULL, 'financeList:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (417, 415, '审核', NULL, 'financeList:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (418, 0, '配置管理', NULL, NULL, 0, 'Connection', 7);
INSERT INTO `sys_menu` VALUES (419, 418, '职称配置', 'professional', NULL, 1, 'DataAnalysis', 2);
INSERT INTO `sys_menu` VALUES (420, 419, '查看', NULL, 'professional:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (421, 419, '添加', NULL, 'professional:add', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (422, 419, '修改', NULL, 'professional:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (423, 419, '删除', NULL, 'professional:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (424, 418, '咨询方式配置', 'ContactInformation', NULL, 1, 'DataLine', 3);
INSERT INTO `sys_menu` VALUES (425, 424, '查看', NULL, 'ContactInformation:list', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (426, 424, '添加', NULL, 'ContactInformation:add', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (427, 424, '修改', NULL, 'ContactInformation:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (428, 424, '删除', NULL, 'ContactInformation:delete', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (429, 0, '全量订单', 'indentList', 'indent:list', 1, 'list', 11);
INSERT INTO `sys_menu` VALUES (430, 0, '律师运营', 'practitionerOps', 'practitioner:ops:list', 1, 'user', 12);
INSERT INTO `sys_menu` VALUES (431, 0, '评价管理', 'evaluateList', 'evaluate:list', 1, 'star', 13);
INSERT INTO `sys_menu` VALUES (432, 0, '会话监管', 'chatSessionList', 'chat:list', 1, 'message', 14);
INSERT INTO `sys_menu` VALUES (433, 0, '预约总览', 'appointmentList', 'appointment:list', 1, 'date', 15);
INSERT INTO `sys_menu` VALUES (434, 0, '意见反馈', 'feedbackList', 'feedback:list', 1, 'edit', 16);
INSERT INTO `sys_menu` VALUES (435, 0, '处方追溯', 'prescriptionList', 'prescription:list', 1, 'documentation', 17);
INSERT INTO `sys_menu` VALUES (436, 0, '咨询人档案', 'consultingProfileList', 'profile:list', 1, 'tickets', 18);
INSERT INTO `sys_menu` VALUES (437, 0, '用户佣金账户', 'referralUserCommission', 'referral:userCommission:list', 1, 'money', 19);
INSERT INTO `sys_menu` VALUES (438, 429, '查看详情', '', 'indent:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (439, 429, '写备注', '', 'indent:remark', 2, '', 2);
INSERT INTO `sys_menu` VALUES (440, 429, '强制取消', '', 'indent:force:cancel', 2, '', 3);
INSERT INTO `sys_menu` VALUES (441, 429, '强制结束', '', 'indent:force:finish', 2, '', 4);
INSERT INTO `sys_menu` VALUES (442, 430, '编辑资料', '', 'practitioner:ops:update', 2, '', 1);
INSERT INTO `sys_menu` VALUES (443, 430, '上下架', '', 'practitioner:ops:shelf', 2, '', 2);
INSERT INTO `sys_menu` VALUES (444, 431, '查看详情', '', 'evaluate:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (445, 431, '显示隐藏', '', 'evaluate:visible', 2, '', 2);
INSERT INTO `sys_menu` VALUES (446, 432, '会话详情', '', 'chat:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (447, 432, '查看消息', '', 'chat:message', 2, '', 2);
INSERT INTO `sys_menu` VALUES (448, 433, '查看详情', '', 'appointment:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (449, 434, '查看详情', '', 'feedback:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (450, 434, '处理反馈', '', 'feedback:handle', 2, '', 2);
INSERT INTO `sys_menu` VALUES (451, 435, '查看详情', '', 'prescription:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (452, 436, '查看详情', '', 'profile:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (453, 437, '查看详情', '', 'referral:userCommission:info', 2, '', 1);
INSERT INTO `sys_menu` VALUES (454, 437, '编辑账户', '', 'referral:userCommission:update', 2, '', 2);
INSERT INTO `sys_menu` VALUES (455, 350, '用户画像', '', 'user:overview', 2, '', 10);
INSERT INTO `sys_menu` VALUES (456, 0, '城市管理', 'cityManage', 'region:city:list', 1, 'location', 145);
INSERT INTO `sys_menu` VALUES (457, 0, '系统通知', 'noticeManage', 'notice:list', 1, 'bell', 131);
INSERT INTO `sys_menu` VALUES (458, 0, '注销审核', 'logoffManage', 'user:logoff:list', 1, 'warning', 25);
INSERT INTO `sys_menu` VALUES (459, 0, '运营配置', 'opsConfig', 'ops:config:list', 1, 'setting', 210);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_user_id` bigint(20) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', '超级管理员', 1, '2020-08-10 14:28:56');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) NULL DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NULL DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1108 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色与菜单对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (984, 1, 403);
INSERT INTO `sys_role_menu` VALUES (985, 1, 404);
INSERT INTO `sys_role_menu` VALUES (986, 1, 350);
INSERT INTO `sys_role_menu` VALUES (987, 1, 351);
INSERT INTO `sys_role_menu` VALUES (988, 1, 352);
INSERT INTO `sys_role_menu` VALUES (989, 1, 353);
INSERT INTO `sys_role_menu` VALUES (990, 1, 455);
INSERT INTO `sys_role_menu` VALUES (991, 1, 396);
INSERT INTO `sys_role_menu` VALUES (992, 1, 397);
INSERT INTO `sys_role_menu` VALUES (993, 1, 415);
INSERT INTO `sys_role_menu` VALUES (994, 1, 416);
INSERT INTO `sys_role_menu` VALUES (995, 1, 417);
INSERT INTO `sys_role_menu` VALUES (996, 1, 354);
INSERT INTO `sys_role_menu` VALUES (997, 1, 355);
INSERT INTO `sys_role_menu` VALUES (998, 1, 356);
INSERT INTO `sys_role_menu` VALUES (999, 1, 357);
INSERT INTO `sys_role_menu` VALUES (1000, 1, 358);
INSERT INTO `sys_role_menu` VALUES (1001, 1, 398);
INSERT INTO `sys_role_menu` VALUES (1002, 1, 399);
INSERT INTO `sys_role_menu` VALUES (1003, 1, 400);
INSERT INTO `sys_role_menu` VALUES (1004, 1, 401);
INSERT INTO `sys_role_menu` VALUES (1005, 1, 402);
INSERT INTO `sys_role_menu` VALUES (1006, 1, 359);
INSERT INTO `sys_role_menu` VALUES (1007, 1, 360);
INSERT INTO `sys_role_menu` VALUES (1008, 1, 361);
INSERT INTO `sys_role_menu` VALUES (1009, 1, 362);
INSERT INTO `sys_role_menu` VALUES (1010, 1, 363);
INSERT INTO `sys_role_menu` VALUES (1011, 1, 364);
INSERT INTO `sys_role_menu` VALUES (1012, 1, 365);
INSERT INTO `sys_role_menu` VALUES (1013, 1, 377);
INSERT INTO `sys_role_menu` VALUES (1014, 1, 378);
INSERT INTO `sys_role_menu` VALUES (1015, 1, 379);
INSERT INTO `sys_role_menu` VALUES (1016, 1, 380);
INSERT INTO `sys_role_menu` VALUES (1017, 1, 381);
INSERT INTO `sys_role_menu` VALUES (1018, 1, 366);
INSERT INTO `sys_role_menu` VALUES (1019, 1, 367);
INSERT INTO `sys_role_menu` VALUES (1020, 1, 368);
INSERT INTO `sys_role_menu` VALUES (1021, 1, 369);
INSERT INTO `sys_role_menu` VALUES (1022, 1, 370);
INSERT INTO `sys_role_menu` VALUES (1023, 1, 371);
INSERT INTO `sys_role_menu` VALUES (1024, 1, 410);
INSERT INTO `sys_role_menu` VALUES (1025, 1, 411);
INSERT INTO `sys_role_menu` VALUES (1026, 1, 412);
INSERT INTO `sys_role_menu` VALUES (1027, 1, 413);
INSERT INTO `sys_role_menu` VALUES (1028, 1, 414);
INSERT INTO `sys_role_menu` VALUES (1029, 1, 418);
INSERT INTO `sys_role_menu` VALUES (1030, 1, 372);
INSERT INTO `sys_role_menu` VALUES (1031, 1, 373);
INSERT INTO `sys_role_menu` VALUES (1032, 1, 374);
INSERT INTO `sys_role_menu` VALUES (1033, 1, 375);
INSERT INTO `sys_role_menu` VALUES (1034, 1, 376);
INSERT INTO `sys_role_menu` VALUES (1035, 1, 419);
INSERT INTO `sys_role_menu` VALUES (1036, 1, 420);
INSERT INTO `sys_role_menu` VALUES (1037, 1, 421);
INSERT INTO `sys_role_menu` VALUES (1038, 1, 422);
INSERT INTO `sys_role_menu` VALUES (1039, 1, 423);
INSERT INTO `sys_role_menu` VALUES (1040, 1, 424);
INSERT INTO `sys_role_menu` VALUES (1041, 1, 425);
INSERT INTO `sys_role_menu` VALUES (1042, 1, 426);
INSERT INTO `sys_role_menu` VALUES (1043, 1, 427);
INSERT INTO `sys_role_menu` VALUES (1044, 1, 428);
INSERT INTO `sys_role_menu` VALUES (1045, 1, 382);
INSERT INTO `sys_role_menu` VALUES (1046, 1, 383);
INSERT INTO `sys_role_menu` VALUES (1047, 1, 384);
INSERT INTO `sys_role_menu` VALUES (1048, 1, 385);
INSERT INTO `sys_role_menu` VALUES (1049, 1, 386);
INSERT INTO `sys_role_menu` VALUES (1050, 1, 387);
INSERT INTO `sys_role_menu` VALUES (1051, 1, 388);
INSERT INTO `sys_role_menu` VALUES (1052, 1, 389);
INSERT INTO `sys_role_menu` VALUES (1053, 1, 390);
INSERT INTO `sys_role_menu` VALUES (1054, 1, 391);
INSERT INTO `sys_role_menu` VALUES (1055, 1, 392);
INSERT INTO `sys_role_menu` VALUES (1056, 1, 393);
INSERT INTO `sys_role_menu` VALUES (1057, 1, 394);
INSERT INTO `sys_role_menu` VALUES (1058, 1, 395);
INSERT INTO `sys_role_menu` VALUES (1059, 1, 405);
INSERT INTO `sys_role_menu` VALUES (1060, 1, 406);
INSERT INTO `sys_role_menu` VALUES (1061, 1, 407);
INSERT INTO `sys_role_menu` VALUES (1062, 1, 408);
INSERT INTO `sys_role_menu` VALUES (1063, 1, 409);
INSERT INTO `sys_role_menu` VALUES (1064, 1, 430);
INSERT INTO `sys_role_menu` VALUES (1065, 1, 442);
INSERT INTO `sys_role_menu` VALUES (1066, 1, 443);
INSERT INTO `sys_role_menu` VALUES (1067, 1, 431);
INSERT INTO `sys_role_menu` VALUES (1068, 1, 444);
INSERT INTO `sys_role_menu` VALUES (1069, 1, 445);
INSERT INTO `sys_role_menu` VALUES (1070, 1, 432);
INSERT INTO `sys_role_menu` VALUES (1071, 1, 446);
INSERT INTO `sys_role_menu` VALUES (1072, 1, 447);
INSERT INTO `sys_role_menu` VALUES (1073, 1, 433);
INSERT INTO `sys_role_menu` VALUES (1074, 1, 448);
INSERT INTO `sys_role_menu` VALUES (1075, 1, 434);
INSERT INTO `sys_role_menu` VALUES (1076, 1, 449);
INSERT INTO `sys_role_menu` VALUES (1077, 1, 450);
INSERT INTO `sys_role_menu` VALUES (1078, 1, 435);
INSERT INTO `sys_role_menu` VALUES (1079, 1, 451);
INSERT INTO `sys_role_menu` VALUES (1080, 1, 436);
INSERT INTO `sys_role_menu` VALUES (1081, 1, 452);
INSERT INTO `sys_role_menu` VALUES (1082, 1, 437);
INSERT INTO `sys_role_menu` VALUES (1083, 1, 453);
INSERT INTO `sys_role_menu` VALUES (1084, 1, 454);
INSERT INTO `sys_role_menu` VALUES (1085, 1, 39);
INSERT INTO `sys_role_menu` VALUES (1086, 1, 82);
INSERT INTO `sys_role_menu` VALUES (1087, 1, 83);
INSERT INTO `sys_role_menu` VALUES (1088, 1, 2);
INSERT INTO `sys_role_menu` VALUES (1089, 1, 15);
INSERT INTO `sys_role_menu` VALUES (1090, 1, 16);
INSERT INTO `sys_role_menu` VALUES (1091, 1, 17);
INSERT INTO `sys_role_menu` VALUES (1092, 1, 18);
INSERT INTO `sys_role_menu` VALUES (1093, 1, 3);
INSERT INTO `sys_role_menu` VALUES (1094, 1, 19);
INSERT INTO `sys_role_menu` VALUES (1095, 1, 20);
INSERT INTO `sys_role_menu` VALUES (1096, 1, 21);
INSERT INTO `sys_role_menu` VALUES (1097, 1, 22);
INSERT INTO `sys_role_menu` VALUES (1098, 1, 4);
INSERT INTO `sys_role_menu` VALUES (1099, 1, 23);
INSERT INTO `sys_role_menu` VALUES (1100, 1, 24);
INSERT INTO `sys_role_menu` VALUES (1101, 1, 25);
INSERT INTO `sys_role_menu` VALUES (1102, 1, 26);
INSERT INTO `sys_role_menu` VALUES (1103, 1, 458);
INSERT INTO `sys_role_menu` VALUES (1104, 1, 457);
INSERT INTO `sys_role_menu` VALUES (1105, 1, 456);
INSERT INTO `sys_role_menu` VALUES (1106, 1, 459);
INSERT INTO `sys_role_menu` VALUES (1107, 1, -666666);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '盐',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `mobile` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `status` tinyint(4) NULL DEFAULT NULL COMMENT '状态  0：禁用   1：正常',
  `create_user_id` bigint(20) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `inviter_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '1cc7f0f4e29524bfbfb2a299dde135e6ebad047b2c0ef70eceb7fbc198293927', 'YKJpTRPDurwTYVsIhd0P', 'root', '13612345678', 1, 1, '2016-11-11 11:11:11', NULL);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(20) NULL DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户与角色对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, 1);
INSERT INTO `sys_user_role` VALUES (2, 13, 1);
INSERT INTO `sys_user_role` VALUES (3, 14, 1);

-- ----------------------------
-- Table structure for sys_user_token
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_token`;
CREATE TABLE `sys_user_token`  (
  `user_id` bigint(20) NOT NULL,
  `token` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'token',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `token`(`token`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户Token' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_token
-- ----------------------------
INSERT INTO `sys_user_token` VALUES (1, '53ce58a087383bc6fc077e784c115408', '2026-05-01 01:49:51', '2025-04-30 13:49:51');

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `sex` int(11) NULL DEFAULT NULL COMMENT '性别 1男 2女',
  `age` int(11) NULL DEFAULT NULL COMMENT '年龄',
  `open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信小程序openId',
  `wx_open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信公众号openId',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '加密盐',
  `apple_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '苹果id',
  `sys_phone` int(11) NULL DEFAULT NULL COMMENT '手机类型 1安卓 2ios',
  `status` int(11) NULL DEFAULT 1 COMMENT '状态 1正常 2禁用',
  `platform` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源 APP 小程序  公众号',
  `client_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'app推送id',
  `is_send_msg` int(11) NULL DEFAULT NULL COMMENT '是否推送消息',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信提现图片',
  `user_type` int(11) NULL DEFAULT 0 COMMENT '用户类型 0未认证 1普通用户 2咨询师用户',
  `is_vip` int(11) NULL DEFAULT 0 COMMENT '是否是会员(0不是 1是)',
  `vip_expire_time` datetime(0) NULL DEFAULT NULL COMMENT '会员到期时间',
  `vip_free_cancel_used` tinyint(4) NOT NULL DEFAULT 0 COMMENT '用户会员周期内免审取消是否已用(0否1是)',
  `practitioner_is_vip` tinyint(4) NULL DEFAULT 0 COMMENT '咨询师会员(0否1是)',
  `practitioner_vip_expire_time` datetime(0) NULL DEFAULT NULL COMMENT '咨询师会员到期时间',
  `vip_end_time` datetime(0) NULL DEFAULT NULL COMMENT 'vip到期时间',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `invitation_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请码',
  `superior_invitation_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请人的邀请码',
  `second_invitation_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '二级邀请码',
  `zhi_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '一级分佣比例',
  `fei_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '二级分佣比例',
  `invite_money` decimal(12, 2) NOT NULL COMMENT '分销收益(可提现，提现扣减)',
  `id_card` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号码',
  `inviter_id` bigint(20) NULL DEFAULT NULL COMMENT '邀请人id',
  `commission_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '佣金比例',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user
-- ----------------------------

-- ----------------------------
-- Table structure for trouble
-- ----------------------------
DROP TABLE IF EXISTS `trouble`;
CREATE TABLE `trouble`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '困扰ID',
  `parent_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '父级困扰ID，0=一级（首页金刚区）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '名称',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标',
  `banner_image` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类页头图URL',
  `sort` int(11) NULL DEFAULT 0 COMMENT '排序',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1007 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '困扰类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of trouble
-- ----------------------------
INSERT INTO `trouble` VALUES (1, 0, '婚姻家事', 'https://tu.mianyazuju.com/2026/08/26/ad87f5ae-87e2-4a89-ad3a-dbf2eb2968eb.png', 'https://tu.mianyazuju.com/2026/08/26/2747307e-6320-4d6f-a1bc-d3daeec7f1e5.png', 1, '离婚、抚养、家暴等家事纠纷', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (2, 0, '合同债务', 'https://tu.mianyazuju.com/2026/08/26/77a75e45-fb5f-4079-96ef-a775447f52e3.png', 'https://tu.mianyazuju.com/2026/08/26/2c4d9456-d4f6-42de-a0c6-adcdd108ed39.png', 2, '合同履行、借贷担保等纠纷', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (3, 0, '劳动人事', 'https://tu.mianyazuju.com/2026/08/26/bb72802f-7cd4-4ad6-afe6-b3d7d6fc50e5.png', 'https://tu.mianyazuju.com/2026/08/26/a4227779-9b72-4a67-8f69-aa7faee7d6e2.png', 3, '劳动仲裁、工伤与社保争议', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (4, 0, '房产物业', 'https://tu.mianyazuju.com/2026/08/26/e3d0870f-77ce-4b9e-a019-eaa3c69a123a.png', 'https://tu.mianyazuju.com/2026/08/26/24295108-83b8-4a0b-b203-7d11d73534d6.png', 4, '买卖租赁、物业邻里纠纷', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (5, 0, '交通事故', 'https://tu.mianyazuju.com/2026/08/26/e255fe8a-54fc-4496-a872-900b9ed1f8ba.png', 'https://tu.mianyazuju.com/2026/08/26/da55f7bb-6d75-479d-9392-be429beb1a38.png', 5, '人伤财损、保险理赔争议', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (6, 0, '刑事辩护', 'https://tu.mianyazuju.com/2026/08/26/3f21b17a-b981-49f5-9cc2-0ab430a6a50d.png', 'https://tu.mianyazuju.com/2026/08/26/7e4ec298-39a5-412f-8c8f-e953b07ced1e.png', 6, '取保候审、辩护与控告', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (7, 0, '公司商事', 'https://tu.mianyazuju.com/2026/08/26/4d05647b-fa4e-4130-8320-e8260077017e.png', 'https://tu.mianyazuju.com/2026/08/26/0a937f84-b6d7-4285-8758-6454f8794371.png', 7, '股权合伙、公司治理与商事争议', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (8, 0, '知识产权', 'https://tu.mianyazuju.com/2026/08/26/fa1493ec-8978-4429-87ef-0867286f9391.png', 'https://tu.mianyazuju.com/2026/08/26/4dcdbe2f-5671-4adc-bbf1-47464f60f2e1.png', 8, '著作权、商标专利维权', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (9, 0, '消费维权', 'https://tu.mianyazuju.com/2026/08/26/d8612742-c3ad-4a9e-a7a1-b30078921336.png', 'https://tu.mianyazuju.com/2026/08/26/4ee85a15-2bf8-4f0a-98f3-f47fbc974bcf.png', 9, '商品服务、平台消费纠纷', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (10, 0, '行政纠纷', 'https://tu.mianyazuju.com/2026/08/26/3aed485f-6dea-41e7-937f-ff6e20287f5e.png', 'https://tu.mianyazuju.com/2026/08/26/e250c329-5a95-4d21-8bf0-be3d53d69d5c.png', 10, '行政处罚、复议与行政诉讼', '2026-08-12 10:37:27', '2026-08-26 17:02:19');
INSERT INTO `trouble` VALUES (101, 1, '离婚纠纷', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (102, 1, '财产分割', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (103, 1, '子女抚养', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (104, 1, '赡养继承', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (105, 1, '家庭暴力', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-12 10:37:27');
INSERT INTO `trouble` VALUES (106, 1, '婚内协议', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (107, 1, '彩礼争议', NULL, NULL, 7, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (201, 2, '民间借贷', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (202, 2, '买卖合同', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (203, 2, '服务合同', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (204, 2, '担保追偿', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (205, 2, '违约责任', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (206, 2, '合同解除', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (207, 2, '工程款纠纷', NULL, NULL, 7, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (208, 2, '租赁合同', NULL, NULL, 8, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (209, 2, '律师执业培训', NULL, NULL, 9, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (210, 2, '债务重组', NULL, NULL, 10, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (301, 3, '劳动仲裁', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (302, 3, '违法解雇', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (303, 3, '工资加班', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (304, 3, '工伤赔偿', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (305, 3, '竞业限制', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (306, 3, '社保公积金', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (307, 3, '劳务派遣', NULL, NULL, 7, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (308, 3, '劳动合同', NULL, NULL, 8, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (309, 3, '职场歧视', NULL, NULL, 9, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (401, 4, '房屋买卖', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (402, 4, '房屋租赁', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (403, 4, '物业纠纷', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (404, 4, '邻里纠纷', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (405, 4, '拆迁补偿', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (406, 4, '共有产权', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (501, 5, '人伤赔偿', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (502, 5, '财产损失', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (503, 5, '保险理赔', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (504, 5, '责任认定', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (505, 5, '肇事逃逸', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (506, 5, '三者险争议', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:56');
INSERT INTO `trouble` VALUES (601, 6, '取保候审', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (602, 6, '审查起诉', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (603, 6, '一审辩护', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (604, 6, '上诉再审', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (605, 6, '刑事控告', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (606, 6, '值班律师', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (701, 7, '股权纠纷', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (702, 7, '合伙争议', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (703, 7, '公司治理', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (704, 7, '商业贿赂', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (705, 7, '破产清算', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (801, 8, '著作权', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (802, 8, '商标维权', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (803, 8, '专利纠纷', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (804, 8, '商业秘密', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (805, 8, '不正当竞争', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (901, 9, '假冒伪劣', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (902, 9, '服务欺诈', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (903, 9, '平台纠纷', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (904, 9, '预付消费', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (905, 9, '退费维权', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (1001, 10, '行政处罚', NULL, NULL, 1, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (1002, 10, '行政复议', NULL, NULL, 2, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (1003, 10, '行政诉讼', NULL, NULL, 3, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (1004, 10, '政府信息公开', NULL, NULL, 4, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (1005, 10, '行政许可', NULL, NULL, 5, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');
INSERT INTO `trouble` VALUES (1006, 10, '国家赔偿', NULL, NULL, 6, NULL, '2026-08-12 10:37:27', '2026-08-26 16:33:57');

-- ----------------------------
-- Table structure for trouble_type
-- ----------------------------
DROP TABLE IF EXISTS `trouble_type`;
CREATE TABLE `trouble_type`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '困扰类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of trouble_type
-- ----------------------------
INSERT INTO `trouble_type` VALUES (1, '家庭婚姻', '2025-10-20 16:21:32', NULL);
INSERT INTO `trouble_type` VALUES (2, '个人成长', '2025-10-20 16:21:52', NULL);
INSERT INTO `trouble_type` VALUES (3, '恋爱心里', '2025-10-20 16:21:58', NULL);

-- ----------------------------
-- Table structure for user_archive
-- ----------------------------
DROP TABLE IF EXISTS `user_archive`;
CREATE TABLE `user_archive`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '姓名',
  `sex` int(11) NULL DEFAULT NULL COMMENT '性别 1=男 2=女',
  `birthday` date NULL DEFAULT NULL COMMENT '出生日期',
  `phone` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系方式',
  `relation` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '与本人关系',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '人物档案' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_archive
-- ----------------------------

-- ----------------------------
-- Table structure for user_comment
-- ----------------------------
DROP TABLE IF EXISTS `user_comment`;
CREATE TABLE `user_comment`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint(20) NOT NULL COMMENT '关联的订单ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师id',
  `user_id` bigint(20) NOT NULL COMMENT '评论的用户ID',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '用户昵称（冗余，避免用户表关联）',
  `user_avatar` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户头像URL',
  `star` tinyint(4) NOT NULL COMMENT '评分星级: 1-5星',
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '评价内容',
  `pics` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '图片URL列表，多个URL用英文逗号分隔',
  `tags` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '标签',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_product_id`(`order_id`) USING BTREE COMMENT '按商品查询评价列表',
  INDEX `idx_user_id`(`user_id`) USING BTREE COMMENT '按用户查询其评价',
  INDEX `idx_create_time`(`create_time`) USING BTREE COMMENT '按时间排序'
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_comment
-- ----------------------------

-- ----------------------------
-- Table structure for user_coupon
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `coupon_id` bigint(20) NULL DEFAULT NULL COMMENT '优惠券id',
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券名称',
  `coupon_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券图片',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券金额',
  `min_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券可使用订单最低金额',
  `status` int(11) NULL DEFAULT NULL COMMENT '优惠券状态 0正常  1已使用  2已失效',
  `expire_day` int(11) NULL DEFAULT NULL COMMENT '有效天数',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券过期时间',
  `use_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券使用时间',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券领取时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 159 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户优惠券表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_coupon
-- ----------------------------

-- ----------------------------
-- Table structure for user_follow
-- ----------------------------
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `practitioner_id` bigint(20) NOT NULL COMMENT '咨询师ID',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_practitioner`(`user_id`, `practitioner_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_practitioner_id`(`practitioner_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户关注咨询师' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_follow
-- ----------------------------

-- ----------------------------
-- Table structure for user_logoff_request
-- ----------------------------
DROP TABLE IF EXISTS `user_logoff_request`;
CREATE TABLE `user_logoff_request`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号快照',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注销原因',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0待审核 1已通过 2已驳回',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核备注',
  `audit_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户注销申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_logoff_request
-- ----------------------------

-- ----------------------------
-- Table structure for user_payment_record
-- ----------------------------
DROP TABLE IF EXISTS `user_payment_record`;
CREATE TABLE `user_payment_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '支付记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '业务订单号（如会员订单、商品订单）',
  `payment_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付单号（系统生成，全局唯一）',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方支付流水号（微信/支付宝等）',
  `amount` decimal(12, 2) NOT NULL COMMENT '支付金额（单位：元）',
  `payment_channel` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '支付渠道: wx=微信, ali=支付宝, paypal=PayPal, stripe=Stripe, balance=余额支付',
  `payment_method` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付方式: APP, WAP, JSAPI, NATIVE, QR_CODE 等',
  `biz_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '业务类型: vip=会员 order=预约订单',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '支付状态: 0=待支付, 1=支付成功, 2=已关闭, 3=支付失败, 4=退款中, 5=已退款',
  `client_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户端类型: iOS, Android, Web, MiniProgram, PC',
  `ip_address` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付发起IP（支持IPv6）',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付成功时间',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `notify_count` int(11) NULL DEFAULT 0 COMMENT '支付回调通知次数',
  `last_notify_time` datetime(0) NULL DEFAULT NULL COMMENT '最后一次回调时间',
  `extra` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '扩展字段（JSON格式，如设备信息、支付参数）',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户支付记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_payment_record
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet`;
CREATE TABLE `user_wallet`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '钱包ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID，全局唯一',
  `amount` decimal(12, 2) NOT NULL COMMENT '消费零钱余额（充值/支付，不可劳务提现）',
  `income_amount` decimal(12, 2) NOT NULL COMMENT '咨询师收益余额（订单结算入账，可提现）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '最后更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户钱包主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet_transaction
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet_transaction`;
CREATE TABLE `user_wallet_transaction`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '交易记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `wallet_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1消费零钱 2咨询师收益',
  `detail_role` tinyint(4) NOT NULL DEFAULT 1 COMMENT '明细角色: 1用户明细 2咨询师明细',
  `transaction_type` tinyint(4) NOT NULL COMMENT '交易类型: 1=充值, 2=消费, 3=退款, 4=提现, 5=系统调整',
  `amount` decimal(12, 2) NOT NULL COMMENT '交易金额（正数）',
  `direction` tinyint(4) NOT NULL COMMENT '资金流向: 1=收入, 2=支出',
  `biz_type` tinyint(4) NULL DEFAULT NULL COMMENT '业务类型: 1=缴纳保证金, 4=提现, 5=退款',
  `biz_id` bigint(20) NULL DEFAULT NULL COMMENT '关联业务ID（如订单ID、会员订单ID）',
  `status` tinyint(4) NOT NULL DEFAULT 2 COMMENT '状态: 1=待处理, 2=已完成, 3=已取消, 4=失败',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易标题',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '交易描述',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '最后更新时间',
  `extra_data` json NULL COMMENT '扩展信息（如支付方式、渠道等）',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户钱包交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet_transaction
-- ----------------------------

-- ----------------------------
-- Table structure for verify_code
-- ----------------------------
DROP TABLE IF EXISTS `verify_code`;
CREATE TABLE `verify_code`  (
  `id` bigint(20) NOT NULL COMMENT 'id',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '手机号',
  `code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '验证码',
  `biz_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '业务标识',
  `status` tinyint(1) NOT NULL COMMENT '状态 1: 未使用 2: 已使用',
  `send_status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '发送状态 1成功 2失败',
  `fail_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '发送失败原因',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of verify_code
-- ----------------------------

-- ----------------------------
-- Table structure for vip_order
-- ----------------------------
DROP TABLE IF EXISTS `vip_order`;
CREATE TABLE `vip_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会员订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '会员订单号',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `target_role` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1用户端 2咨询师端',
  `plan_id` bigint(20) NOT NULL COMMENT '套餐ID',
  `plan_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '套餐名称快照',
  `month` int(11) NOT NULL COMMENT '购买月数',
  `amount` decimal(10, 2) NOT NULL COMMENT '支付金额',
  `pay_channel` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付渠道 wallet/wx/ali',
  `pay_trade_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易类型',
  `order_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已取消',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方支付流水号',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_plan_id`(`plan_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会员购买订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_order
-- ----------------------------

-- ----------------------------
-- Table structure for vip_plan
-- ----------------------------
DROP TABLE IF EXISTS `vip_plan`;
CREATE TABLE `vip_plan`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会员名称',
  `days` int(11) NULL DEFAULT NULL COMMENT '权益天数（有值则优先于月数）',
  `month` int(11) NULL DEFAULT NULL COMMENT '月数',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '会员价格',
  `original_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '套餐角标/描述',
  `graphic_discount_rate` decimal(5, 4) NULL DEFAULT 0.8800 COMMENT '图文咨询会员折扣率(0~1)',
  `phone_discount_rate` decimal(5, 4) NULL DEFAULT 0.8800 COMMENT '电话咨询会员折扣率(0~1)',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `target_role` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1用户端 2咨询师端',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会员套餐' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_plan
-- ----------------------------
INSERT INTO `vip_plan` VALUES (2, '月卡', 30, 1, 9.90, 99.00, '新人体验', 0.9000, 0.9000, 1, 1, '2025-08-07 16:50:06', '2024-07-15 09:23:37');
INSERT INTO `vip_plan` VALUES (3, '季卡', 90, 3, 29.90, 199.00, '超值季卡', 0.8800, 0.8800, 2, 1, '2025-08-07 16:50:06', '2023-07-14 11:15:27');
INSERT INTO `vip_plan` VALUES (4, '年卡', 365, 12, 99.00, 399.00, '全年畅享', 0.8000, 0.8000, 3, 1, '2025-08-07 16:50:06', '2023-07-14 11:15:41');
INSERT INTO `vip_plan` VALUES (9, '充值周卡', 7, 0, 19.00, 29.00, '限时65折', 0.8800, 0.8800, 1, 2, NULL, NULL);
INSERT INTO `vip_plan` VALUES (10, '充值月卡', 30, 1, 29.00, 59.00, '限时49折', 0.8800, 0.8800, 2, 2, NULL, NULL);
INSERT INTO `vip_plan` VALUES (11, '充值年卡', 365, 12, 39.00, 129.00, '0.1元/天', 0.8800, 0.8800, 3, 2, NULL, NULL);

-- ----------------------------
-- Table structure for vip_rights
-- ----------------------------
DROP TABLE IF EXISTS `vip_rights`;
CREATE TABLE `vip_rights`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图标',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '权益说明',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `target_role` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1用户端 2咨询师端',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '会员特权' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_rights
-- ----------------------------
INSERT INTO `vip_rights` VALUES (9, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/d3a4bc6e9765d8c2fb06bc4777b37d38.png', '影响力加速', '综合推荐中曝光权重额外+1000', 1, 2, '2026-08-20 13:37:21', '2026-08-21 13:43:00');
INSERT INTO `vip_rights` VALUES (10, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/f9678450a0e089370d0165af3bbd9180.png', '优先推荐', '综合推荐结果中优先展示', 2, 2, '2026-08-20 13:37:21', '2026-08-21 13:43:00');
INSERT INTO `vip_rights` VALUES (11, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/e726cfe3a130aa187cc44a613fe20a47.png', '快速认证', '入驻审核队列优先处理', 3, 2, '2026-08-20 13:37:21', '2026-08-21 13:43:00');
INSERT INTO `vip_rights` VALUES (12, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/21/db211994b1f3a0add7168470d00a6f42.png', '尊享标识', '主页与列表展示会员专属角标', 4, 2, '2026-08-20 13:37:21', '2026-08-21 13:19:08');
INSERT INTO `vip_rights` VALUES (20, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/51de727c53f304870bd43fbd3c6d5ce6.png', '法律咨询折扣', '按套餐享图文/电话折扣', 1, 1, '2026-08-20 15:24:06', '2026-08-26 16:33:57');
INSERT INTO `vip_rights` VALUES (21, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/0e46fc1b1b97ffc956b0b70f056041a3.png', 'VIP专属优惠券', '会员专享', 2, 1, '2026-08-20 15:24:06', '2026-08-20 15:24:06');
INSERT INTO `vip_rights` VALUES (22, 'https://xianyu.xianmaxiong.com/file/uploadPath/2026/08/20/d7202e9402636573245939d347b6d25d.png', '无理由取消', '周期内1次·待咨询免审全额原路退', 3, 1, '2026-08-20 15:24:06', '2026-08-20 15:24:06');

-- ----------------------------
-- Table structure for withdraw_record
-- ----------------------------
DROP TABLE IF EXISTS `withdraw_record`;
CREATE TABLE `withdraw_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `actual_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际到账金额',
  `service_fee` decimal(10, 2) NULL DEFAULT NULL COMMENT '手续费',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态 1发起提现 2提现成功 3拒绝提现',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '拒绝理由',
  `account_type` int(11) NULL DEFAULT NULL COMMENT '提现账户 1微信 2支付宝',
  `wallet_type` tinyint(4) NOT NULL DEFAULT 2 COMMENT '1消费零钱 2咨询师收益',
  `withdraw_time` datetime(0) NULL DEFAULT NULL COMMENT '转账时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdraw_record
-- ----------------------------

-- ----------------------------
-- Table structure for withdrawal_account
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal_account`;
CREATE TABLE `withdrawal_account`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `account_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户名称',
  `account_number` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账号或微信收款码图片URL',
  `type` tinyint(4) NOT NULL COMMENT '账户类型: 1 微信 2 支付宝',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '提现账号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdrawal_account
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
