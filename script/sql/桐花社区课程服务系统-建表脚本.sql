-- =====================================================================
-- 桐花社区课程服务系统 · 数据库建表脚本
-- 依据：《桐花社区课程服务系统数据库设计文档》TH-DBD-001 v1.0
-- 数据库：MySQL 8.0.16+ / InnoDB / utf8mb4 / utf8mb4_0900_ai_ci
-- 说明：
--   1. 表名统一 `th_域前缀_业务名`，域前缀 sys/biz/ast/chk/msg/trade；
--   2. 不使用外键，关联与不变量由应用层保证；
--   3. 主键统一 BIGINT UNSIGNED 雪花 ID，应用侧生成；
--   4. 所有表含 del_flag、created_at、updated_at；需留痕的表可按需追加
--      created_by/updated_by（BIGINT UNSIGNED NULL）；
--   5. 金额统一 BIGINT（分），时间统一 DATETIME（Asia/Shanghai）；
--   6. 脚本可重复执行（CREATE TABLE IF NOT EXISTS），不删除既有数据。
-- =====================================================================

SET NAMES utf8mb4;

-- =====================================================================
-- 3.1 系统与账号域
-- =====================================================================

-- 3.1.1 社区（站点）
CREATE TABLE IF NOT EXISTS th_sys_community (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  community_code VARCHAR(32) NOT NULL COMMENT '社区编号（人工录入，唯一，创建后不可修改）',
  name VARCHAR(64) NOT NULL COMMENT '社区名称',
  address VARCHAR(255) NOT NULL COMMENT '地址',
  latitude DECIMAL(10,6) DEFAULT NULL COMMENT '纬度（仅用于就近推荐）',
  longitude DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED/DISABLED',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 逻辑删除后允许重建同名/同编码社区，唯一性由应用层查重保证
  KEY idx_community_code (community_code),
  KEY idx_name (name),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社区（站点）';

-- 3.1.2 社区变更申请
CREATE TABLE IF NOT EXISTS th_sys_community_change_apply (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '申请人账号',
  from_community_id BIGINT UNSIGNED NOT NULL COMMENT '当前社区',
  to_community_id BIGINT UNSIGNED NOT NULL COMMENT '目标社区',
  reason VARCHAR(255) NOT NULL COMMENT '申请理由',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
  audit_by BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人',
  audit_at DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见（驳回必填）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_account_status (account_id, status),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='社区变更申请';

-- 3.1.3 居民账号
CREATE TABLE IF NOT EXISTS th_sys_account (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  openid VARCHAR(64) NOT NULL COMMENT '微信 openid',
  unionid VARCHAR(64) DEFAULT NULL COMMENT '微信 unionid',
  real_name VARCHAR(32) DEFAULT NULL COMMENT '真实姓名',
  avatar_url VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
  phone VARCHAR(20) NOT NULL COMMENT '手机号（账号唯一标识，出参脱敏）',
  password VARCHAR(128) NOT NULL COMMENT '密码（BCrypt 加密）',
  community_id BIGINT UNSIGNED NOT NULL COMMENT '所属社区（注册后不可自行更改）',
  inviter_id BIGINT UNSIGNED DEFAULT NULL COMMENT '邀请人账号ID',
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED/DISABLED',
  register_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  last_login_at DATETIME DEFAULT NULL COMMENT '最近登录时间',
  privacy_confirmed_at DATETIME DEFAULT NULL COMMENT '隐私政策确认时间',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_openid (openid),
  UNIQUE KEY uk_phone (phone),
  KEY idx_community_status (community_id, status),
  KEY idx_inviter (inviter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='居民账号';

-- ----------------------------
-- 数据库变更脚本（从旧版升级）
-- 执行前提：th_sys_account 已按旧版创建
-- ----------------------------
-- ALTER TABLE th_sys_account DROP COLUMN IF EXISTS nickname;
-- ALTER TABLE th_sys_account DROP COLUMN IF EXISTS avatar_url;
-- ALTER TABLE th_sys_account ADD COLUMN password VARCHAR(128) NOT NULL DEFAULT '' COMMENT '密码（BCrypt 加密）';
-- ALTER TABLE th_sys_account MODIFY COLUMN phone VARCHAR(20) NOT NULL COMMENT '手机号（账号唯一标识）';
-- ALTER TABLE th_sys_account DROP INDEX idx_phone;
-- ALTER TABLE th_sys_account ADD UNIQUE KEY uk_phone (phone);

-- 3.1.4 账号角色
CREATE TABLE IF NOT EXISTS th_sys_account_role (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  role_code VARCHAR(16) NOT NULL COMMENT '角色：STUDENT/TEACHER/DISTRIBUTOR/OPERATOR/ADMIN',
  biz_ref_id BIGINT UNSIGNED DEFAULT NULL COMMENT '关联业务对象（TEACHER 时存 th_sys_teacher.id）',
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/DISABLED',
  granted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '授予时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_account_role (account_id, role_code),
  KEY idx_role_status (role_code, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账号角色集合';

-- 3.1.5 关联上课人
CREATE TABLE IF NOT EXISTS th_sys_related_person (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '所属账号',
  type VARCHAR(8) NOT NULL COMMENT '类型：CHILD/ELDER',
  name VARCHAR(32) NOT NULL COMMENT '姓名（逻辑删除后保留原值）',
  age TINYINT UNSIGNED NOT NULL COMMENT '年龄（0~120）',
  deleted_at DATETIME DEFAULT NULL COMMENT '删除时间（del_flag=1 时写入）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_account_type (account_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='关联上课人（孩子/老人）';

-- 3.1.6 老师档案
CREATE TABLE IF NOT EXISTS th_sys_teacher (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED DEFAULT NULL COMMENT '关联账号（老师本人微信账号，外聘教师可为空）',
  name VARCHAR(32) NOT NULL COMMENT '姓名',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  password VARCHAR(100) DEFAULT NULL COMMENT '登录密码（BCrypt 加密；绑定居民账号时以居民账号密码为准）',
  avatar_url VARCHAR(512) DEFAULT NULL COMMENT '头像',
  intro TEXT COMMENT '简介',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '所属社区（外聘教师可为空；绑定居民账号时以账号所在社区为准）',
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED/DISABLED',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 逻辑删除后允许同账号重建老师档案，唯一性由应用层查重保证
  KEY idx_account (account_id),
  KEY idx_community_status (community_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='老师档案';

-- 3.1.7 限制约课记录
CREATE TABLE IF NOT EXISTS th_sys_booking_limit (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  reason VARCHAR(255) NOT NULL COMMENT '限制原因',
  noshow_count INT NOT NULL DEFAULT 0 COMMENT '触发时的爽约次数',
  start_at DATETIME NOT NULL COMMENT '生效时间',
  end_at DATETIME NOT NULL COMMENT '解除时间',
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/RELEASED/REVOKED',
  operator_id BIGINT UNSIGNED DEFAULT NULL COMMENT '设置人（系统触发为空）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_account_status (account_id, status),
  KEY idx_end_at (end_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='限制约课记录';

-- 3.1.8 限制约课申诉
CREATE TABLE IF NOT EXISTS th_sys_appeal (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  limit_id BIGINT UNSIGNED DEFAULT NULL COMMENT '关联限制记录',
  reason VARCHAR(500) NOT NULL COMMENT '申诉理由',
  images JSON DEFAULT NULL COMMENT '图片地址数组',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
  audit_by BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人',
  audit_at DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_account_status (account_id, status),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='限制约课申诉';

-- 3.1.9 业务参数
CREATE TABLE IF NOT EXISTS th_sys_config_param (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  param_key VARCHAR(64) NOT NULL COMMENT '参数键',
  param_value VARCHAR(255) NOT NULL COMMENT '参数值',
  value_type VARCHAR(16) NOT NULL DEFAULT 'STRING' COMMENT '值类型：INT/STRING/DECIMAL/BOOL/JSON',
  group_name VARCHAR(32) DEFAULT NULL COMMENT '分组（预约/核销/权益/交易…）',
  remark VARCHAR(255) DEFAULT NULL COMMENT '说明',
  edit_flag TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许后台修改',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 逻辑删除后允许重建同键参数，唯一性由应用层查重保证
  KEY idx_param_key (param_key),
  KEY idx_group (group_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='业务参数';

-- 3.1.10 操作审计日志（只插入，不更新、不删除）
CREATE TABLE IF NOT EXISTS th_sys_audit_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  operator_id BIGINT UNSIGNED NOT NULL COMMENT '操作人 ID',
  operator_name VARCHAR(64) DEFAULT NULL COMMENT '操作人名称快照',
  operator_role VARCHAR(16) DEFAULT NULL COMMENT '角色',
  module VARCHAR(32) NOT NULL COMMENT '模块（course/asset/order…）',
  action VARCHAR(64) NOT NULL COMMENT '动作（MANUAL_ADD/REFUND…）',
  biz_type VARCHAR(32) DEFAULT NULL COMMENT '业务类型',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务 ID',
  before_value JSON DEFAULT NULL COMMENT '变更前快照',
  after_value JSON DEFAULT NULL COMMENT '变更后快照',
  reason VARCHAR(255) DEFAULT NULL COMMENT '原因（资金/次数类必填）',
  ip VARCHAR(64) DEFAULT NULL COMMENT '来源 IP',
  trace_id VARCHAR(64) DEFAULT NULL COMMENT '链路 ID',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_biz (biz_type, biz_id),
  KEY idx_operator_time (operator_id, created_at),
  KEY idx_module_time (module, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作审计日志';

-- 3.1.11 任务失败明细
CREATE TABLE IF NOT EXISTS th_sys_job_fail_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  job_name VARCHAR(64) NOT NULL COMMENT '任务名',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务 ID',
  error_msg VARCHAR(1000) DEFAULT NULL COMMENT '错误摘要',
  retry_count INT NOT NULL DEFAULT 0 COMMENT '已重试次数',
  status VARCHAR(16) NOT NULL DEFAULT 'FAILED' COMMENT '状态：FAILED/FIXED',
  fixed_at DATETIME DEFAULT NULL COMMENT '修复时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_job_status (job_name, status),
  KEY idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务失败明细';

-- =====================================================================
-- 3.2 课程与排期域
-- =====================================================================

-- 3.2.1 场地
CREATE TABLE IF NOT EXISTS th_biz_room (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  community_id BIGINT UNSIGNED NOT NULL COMMENT '所属社区',
  name VARCHAR(64) NOT NULL COMMENT '场地名称',
  capacity INT NOT NULL DEFAULT 0 COMMENT '场地容纳人数',
  location VARCHAR(128) DEFAULT NULL COMMENT '位置（楼栋/楼层/房间号）',
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED 启用 / DISABLED 停用',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_community_status (community_id, status),
  KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='场地';

-- 3.2.2 课程
CREATE TABLE IF NOT EXISTS th_biz_course (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  community_id BIGINT UNSIGNED NOT NULL COMMENT '所属社区',
  name VARCHAR(64) NOT NULL COMMENT '课程名称',
  category VARCHAR(32) DEFAULT NULL COMMENT '课程分类（字典 course_category）',
  cover_url VARCHAR(512) DEFAULT NULL COMMENT '封面',
  detail TEXT COMMENT '课程详情',
  teacher_id BIGINT UNSIGNED NOT NULL COMMENT '授课教师',
  form VARCHAR(32) NOT NULL COMMENT '课程形态（字典 course_form）',
  audience VARCHAR(32) NOT NULL COMMENT '适合人群（字典 course_audience）',
  price BIGINT NOT NULL DEFAULT 0 COMMENT '课程费用（分）；公益课为 0',
  capacity INT NOT NULL DEFAULT 0 COMMENT '课程人数上限（班期与时段未单独设置时继承此值）',
  card_types VARCHAR(255) DEFAULT NULL COMMENT '适用卡类型（卡种商品 ID，逗号分隔）',
  public_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否公益课',
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT 草稿 / PUBLISHED 已发布 / OFFLINE 已下架',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_community_status (community_id, status),
  KEY idx_teacher (teacher_id),
  KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程';

-- 3.2.3 时段 / 班期课次
CREATE TABLE IF NOT EXISTS th_biz_course_session (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  course_id BIGINT UNSIGNED NOT NULL COMMENT '课程',
  term_id BIGINT UNSIGNED DEFAULT NULL COMMENT '班期 ID；散课为 NULL',
  community_id BIGINT UNSIGNED NOT NULL COMMENT '社区（冗余，便于按社区过滤）',
  room_id BIGINT UNSIGNED DEFAULT NULL COMMENT '场地；NULL 不参与场地冲突',
  room_name VARCHAR(64) DEFAULT NULL COMMENT '场地名称快照',
  session_date DATE NOT NULL COMMENT '上课日期',
  start_time TIME NOT NULL COMMENT '开始时刻',
  end_time TIME NOT NULL COMMENT '结束时刻',
  capacity INT NOT NULL COMMENT '单场名额',
  booked INT NOT NULL DEFAULT 0 COMMENT '已占名额（有效预约数）',
  status VARCHAR(16) NOT NULL DEFAULT 'OPEN' COMMENT '状态：OPEN/FULL/CANCELLED/FINISHED',
  seq_no INT DEFAULT NULL COMMENT '班期内课次序号（第 n 次）',
  slot_key VARCHAR(32) GENERATED ALWAYS AS (
    CASE WHEN status IN ('OPEN','FULL') AND del_flag = 0
         THEN CONCAT(session_date, '#', start_time)
         ELSE NULL END
  ) STORED COMMENT '生成列：场地在读时段键，取消或删除后自动释放',
  cancel_reason VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_room_slot (room_id, slot_key),
  KEY idx_date_status (session_date, status),
  KEY idx_community_date (community_id, session_date, status),
  KEY idx_term (term_id, seq_no),
  KEY idx_course_date (course_id, session_date),
  CONSTRAINT ck_session_time CHECK (end_time > start_time),
  CONSTRAINT ck_session_booked CHECK (booked >= 0 AND booked <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='时段/班期课次';

-- 3.2.4 班期
CREATE TABLE IF NOT EXISTS th_biz_class_term (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  course_id BIGINT UNSIGNED NOT NULL COMMENT '课程（form=TERM）',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '社区；为空继承课程所属社区',
  name VARCHAR(64) NOT NULL COMMENT '班期名称',
  teacher_id BIGINT UNSIGNED DEFAULT NULL COMMENT '本期授课老师；为空继承课程老师',
  room_id BIGINT UNSIGNED DEFAULT NULL COMMENT '场地',
  room_name VARCHAR(64) DEFAULT NULL COMMENT '场地名称快照',
  start_date DATE NOT NULL COMMENT '开班日期',
  end_date DATE NOT NULL COMMENT '结束日期',
  weekdays VARCHAR(16) NOT NULL COMMENT '上课周次，如 3 或 2,4',
  start_time TIME NOT NULL COMMENT '每次开始时刻',
  end_time TIME NOT NULL COMMENT '每次结束时刻',
  total_sessions INT NOT NULL COMMENT '总课次',
  capacity INT DEFAULT NULL COMMENT '本期招生上限；为空继承课程人数上限',
  enrolled INT NOT NULL DEFAULT 0 COMMENT '已报名数（上限为本期招生上限）',
  price BIGINT NOT NULL DEFAULT 0 COMMENT '整期售价（分）；0 元为公益班期',
  enroll_deadline DATETIME DEFAULT NULL COMMENT '报名截止',
  status VARCHAR(16) NOT NULL DEFAULT 'ENROLLING' COMMENT '状态：ENROLLING/STARTED/FINISHED/CANCELLED',
  cancel_reason VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_course_status (course_id, status),
  KEY idx_community_status (community_id, status),
  KEY idx_start_date (start_date),
  CONSTRAINT ck_term_sessions CHECK (total_sessions >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班期';

-- 3.2.5 调课申请
CREATE TABLE IF NOT EXISTS th_biz_reschedule_apply (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  session_id BIGINT UNSIGNED NOT NULL COMMENT '原时段',
  teacher_id BIGINT UNSIGNED NOT NULL COMMENT '申请老师',
  reason VARCHAR(255) NOT NULL COMMENT '调课原因',
  expect_date DATE NOT NULL COMMENT '期望日期',
  expect_start TIME NOT NULL COMMENT '期望开始',
  expect_end TIME NOT NULL COMMENT '期望结束',
  affected_count INT NOT NULL DEFAULT 0 COMMENT '受影响预约数（提交时快照）',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
  audit_by BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人',
  audit_at DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_teacher_status (teacher_id, status),
  KEY idx_session (session_id),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='调课申请';

-- =====================================================================
-- 3.3 预约与核销域
-- =====================================================================

-- 3.3.1 预约
CREATE TABLE IF NOT EXISTS th_biz_booking (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  booking_no VARCHAR(32) NOT NULL COMMENT '业务单号',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号所有者',
  session_id BIGINT UNSIGNED NOT NULL COMMENT '时段/课次',
  course_id BIGINT UNSIGNED NOT NULL COMMENT '课程（冗余）',
  term_id BIGINT UNSIGNED DEFAULT NULL COMMENT '班期（冗余）',
  source VARCHAR(16) NOT NULL COMMENT '来源：DROP_IN/TERM',
  asset_id BIGINT UNSIGNED DEFAULT NULL COMMENT '使用的权益账户；0 元课为 NULL',
  freeze_id BIGINT UNSIGNED DEFAULT NULL COMMENT '冻结单；0 元课为 NULL',
  free_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否 0 元课',
  related_id BIGINT UNSIGNED DEFAULT NULL COMMENT '关联上课人 ID（可选）',
  related_name VARCHAR(32) DEFAULT NULL COMMENT '关联人姓名快照（删除后仍可展示）',
  related_type VARCHAR(8) DEFAULT NULL COMMENT '关联人类型：CHILD/ELDER',
  status VARCHAR(16) NOT NULL DEFAULT 'BOOKED' COMMENT '状态：BOOKED/COMPLETED/CANCELLED/NO_SHOW/ABSENT',
  active_flag TINYINT GENERATED ALWAYS AS (
    CASE WHEN status = 'BOOKED' THEN 1 ELSE NULL END
  ) STORED COMMENT '生成列：有效预约标识',
  cancel_at DATETIME DEFAULT NULL COMMENT '取消时间',
  cancel_type VARCHAR(16) DEFAULT NULL COMMENT '取消方：STUDENT/OPERATOR/SYSTEM',
  checkin_at DATETIME DEFAULT NULL COMMENT '核销时间（冗余）',
  checkin_code VARCHAR(32) DEFAULT NULL COMMENT '核销码（到店出示，扫码/输码核销）',
  idem_key VARCHAR(64) DEFAULT NULL COMMENT '幂等键',
  session_date DATE NOT NULL COMMENT '课程日期（冗余）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_booking_no (booking_no),
  UNIQUE KEY uk_checkin_code (checkin_code),
  UNIQUE KEY uk_idem (idem_key),
  UNIQUE KEY uk_account_session_active (account_id, session_id, active_flag),
  KEY idx_session_status (session_id, status),
  KEY idx_account_status (account_id, status, session_date),
  KEY idx_term_account (term_id, account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约（散课与班期课次）';

-- 3.3.2 核销记录
CREATE TABLE IF NOT EXISTS th_chk_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  biz_type VARCHAR(32) NOT NULL COMMENT '核销业务类型：BOOKING/GROUPBUY_ORDER',
  biz_id BIGINT UNSIGNED NOT NULL COMMENT '业务 ID',
  booking_id BIGINT UNSIGNED DEFAULT NULL COMMENT '预约 ID（BOOKING 时有值）',
  session_id BIGINT UNSIGNED DEFAULT NULL COMMENT '时段（冗余）',
  account_id BIGINT UNSIGNED DEFAULT NULL COMMENT '学员账号（冗余）',
  related_id BIGINT UNSIGNED DEFAULT NULL COMMENT '关联上课人',
  related_name VARCHAR(32) DEFAULT NULL COMMENT '关联人姓名快照',
  operator_id BIGINT UNSIGNED NOT NULL COMMENT '核销人',
  operator_role VARCHAR(16) NOT NULL COMMENT '核销人角色：TEACHER/OPERATOR',
  checkin_type VARCHAR(16) NOT NULL COMMENT '核销方式：QR/NUM/MANUAL/BATCH',
  checkin_at DATETIME NOT NULL COMMENT '核销时间',
  proxy_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否后台代核销',
  proxy_reason VARCHAR(255) DEFAULT NULL COMMENT '代核销原因（代核销必填）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_biz (biz_type, biz_id),
  KEY idx_session (session_id),
  KEY idx_operator_time (operator_id, checkin_at),
  KEY idx_account (account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='核销记录';

-- 3.3.3 补核销申请
CREATE TABLE IF NOT EXISTS th_chk_makeup_apply (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  booking_id BIGINT UNSIGNED NOT NULL COMMENT '预约',
  teacher_id BIGINT UNSIGNED NOT NULL COMMENT '申请老师',
  reason VARCHAR(255) NOT NULL COMMENT '补核销原因',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
  audit_by BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人',
  audit_at DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_booking (booking_id),
  KEY idx_teacher_status (teacher_id, status),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='补核销申请';

-- =====================================================================
-- 3.4 交易域
-- =====================================================================

-- 3.4.1 卡种商品
CREATE TABLE IF NOT EXISTS th_biz_asset_product (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '适用社区；NULL 表示全部社区',
  name VARCHAR(64) NOT NULL COMMENT '商品名称',
  asset_type VARCHAR(16) NOT NULL COMMENT '类型：CARD/MONTHLY/SINGLE',
  total_qty INT NOT NULL COMMENT '总次数；SINGLE 恒为 1；MONTHLY 为 0',
  valid_days INT NOT NULL COMMENT '有效天数（自支付成功起算）',
  daily_limit INT DEFAULT NULL COMMENT '月卡每日可约节数；其他类型为 NULL',
  price BIGINT NOT NULL COMMENT '售价（分）',
  status VARCHAR(16) NOT NULL DEFAULT 'ON_SALE' COMMENT '状态：ON_SALE/OFF_SALE',
  remark VARCHAR(255) DEFAULT NULL COMMENT '购买须知',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_type_status (asset_type, status),
  KEY idx_community (community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='次卡/通兑月卡/单次课商品';

-- 3.4.2 订单
CREATE TABLE IF NOT EXISTS th_biz_order (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  order_no VARCHAR(32) NOT NULL COMMENT '订单号',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '下单账号',
  community_id BIGINT UNSIGNED NOT NULL COMMENT '社区（冗余）',
  order_type VARCHAR(16) NOT NULL COMMENT '类型：SINGLE/CARD/MONTHLY/TERM/RECHARGE/GROUPBUY',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务对象 ID（商品/班期/档位/活动）',
  biz_snapshot JSON DEFAULT NULL COMMENT '商品信息快照（名称、单价、次数、有效期）',
  term_id BIGINT UNSIGNED DEFAULT NULL COMMENT '班期 ID',
  related_id BIGINT UNSIGNED DEFAULT NULL COMMENT '报名关联上课人',
  related_name VARCHAR(32) DEFAULT NULL COMMENT '关联人姓名快照',
  group_id BIGINT UNSIGNED DEFAULT NULL COMMENT '拼团实例 ID（团购订单）',
  qty INT NOT NULL DEFAULT 1 COMMENT '数量',
  goods_amount BIGINT NOT NULL COMMENT '商品金额（分）',
  coupon_id BIGINT UNSIGNED DEFAULT NULL COMMENT '使用的券',
  coupon_discount BIGINT NOT NULL DEFAULT 0 COMMENT '券抵扣（分）',
  balance_deduct BIGINT NOT NULL DEFAULT 0 COMMENT '余额抵扣（分）',
  pay_amount BIGINT NOT NULL COMMENT '实付（分）',
  freight_amount BIGINT NOT NULL DEFAULT 0 COMMENT '运费（分），本期恒为 0',
  commission_rate DECIMAL(5,4) DEFAULT NULL COMMENT '下单时佣金比例快照',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/PAID/COMPLETED/CANCELLED/CLOSED/REFUNDING/REFUNDED',
  paid_at DATETIME DEFAULT NULL COMMENT '支付时间',
  completed_at DATETIME DEFAULT NULL COMMENT '完成时间',
  closed_at DATETIME DEFAULT NULL COMMENT '关闭时间',
  close_reason VARCHAR(64) DEFAULT NULL COMMENT '关闭原因（超时/用户取消/系统）',
  idem_key VARCHAR(64) DEFAULT NULL COMMENT '幂等键',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  UNIQUE KEY uk_idem (idem_key),
  KEY idx_account_status (account_id, status, created_at),
  KEY idx_type_status (order_type, status),
  KEY idx_biz (biz_id),
  CONSTRAINT ck_order_amount CHECK (pay_amount = goods_amount - coupon_discount - balance_deduct AND pay_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统一订单';

-- 3.4.3 支付单
CREATE TABLE IF NOT EXISTS th_biz_payment_record (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  out_trade_no VARCHAR(64) NOT NULL COMMENT '商户支付单号',
  order_id BIGINT UNSIGNED NOT NULL COMMENT '订单 ID',
  order_no VARCHAR(32) NOT NULL COMMENT '订单号（冗余）',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '付款账号',
  amount BIGINT NOT NULL COMMENT '支付金额（分）',
  channel VARCHAR(16) NOT NULL DEFAULT 'WXPAY' COMMENT '支付渠道',
  transaction_id VARCHAR(64) DEFAULT NULL COMMENT '微信支付单号',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/SUCCESS/FAILED/CLOSED',
  paid_at DATETIME DEFAULT NULL COMMENT '支付成功时间',
  notify_body JSON DEFAULT NULL COMMENT '回调原文（脱敏后）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_out_trade_no (out_trade_no),
  UNIQUE KEY uk_transaction (transaction_id),
  KEY idx_order (order_id),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付单';

-- 3.4.4 退款单
CREATE TABLE IF NOT EXISTS th_biz_order_refund (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  refund_no VARCHAR(32) NOT NULL COMMENT '退款单号',
  order_id BIGINT UNSIGNED NOT NULL COMMENT '订单 ID',
  order_no VARCHAR(32) NOT NULL COMMENT '订单号（冗余）',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  refund_amount BIGINT NOT NULL COMMENT '退款金额（分）',
  reason VARCHAR(255) NOT NULL COMMENT '退款原因',
  operator_id BIGINT UNSIGNED NOT NULL COMMENT '操作人',
  status VARCHAR(16) NOT NULL DEFAULT 'PROCESSING' COMMENT '状态：PROCESSING/SUCCESS/FAILED',
  wx_refund_id VARCHAR(64) DEFAULT NULL COMMENT '微信退款单号',
  refunded_at DATETIME DEFAULT NULL COMMENT '退款完成时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_refund_no (refund_no),
  KEY idx_order (order_id),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款单';

-- 3.4.5 充值档位
CREATE TABLE IF NOT EXISTS th_biz_recharge_plan (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  name VARCHAR(64) NOT NULL COMMENT '档位名称',
  pay_amount BIGINT NOT NULL COMMENT '实付金额（分）',
  gift_balance BIGINT NOT NULL DEFAULT 0 COMMENT '赠送金额（分）',
  gift_coupon_ids VARCHAR(255) DEFAULT NULL COMMENT '赠送券模板 ID（逗号分隔）',
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED/DISABLED',
  sort_no INT NOT NULL DEFAULT 0 COMMENT '排序',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_sort (status, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='充值档位';

-- 3.4.6 充值订单复用 th_biz_order（order_type='RECHARGE'），不单独建表

-- 3.4.7 券模板
CREATE TABLE IF NOT EXISTS th_biz_coupon_template (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  name VARCHAR(64) NOT NULL COMMENT '券名称',
  coupon_type VARCHAR(16) NOT NULL COMMENT '类型：FULL_CUT/DISCOUNT/GIFT',
  face_value BIGINT DEFAULT NULL COMMENT '面额（分），满减券使用',
  discount_rate DECIMAL(4,2) DEFAULT NULL COMMENT '折扣率（如 0.85），折扣券使用',
  threshold_amount BIGINT NOT NULL DEFAULT 0 COMMENT '使用门槛（分）',
  valid_days INT DEFAULT NULL COMMENT '领取后有效天数（与固定有效期二选一）',
  valid_from DATETIME DEFAULT NULL COMMENT '固定有效期起',
  valid_to DATETIME DEFAULT NULL COMMENT '固定有效期止',
  apply_scope VARCHAR(32) NOT NULL DEFAULT 'ALL' COMMENT '适用范围：ALL/COURSE/GROUPBUY/RECHARGE',
  gift_desc VARCHAR(255) DEFAULT NULL COMMENT '赠品说明，赠品券使用',
  claim_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否开放用户自助领取：0否 1是',
  new_user_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否新用户注册自动发放：0否 1是',
  invite_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否邀请新人奖励券：0否 1是',
  per_user_limit INT NOT NULL DEFAULT 1 COMMENT '每人限领数量（自助领取）',
  claim_community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '限定可领取社区；NULL 不限',
  total_qty INT DEFAULT NULL COMMENT '发放总量；NULL 不限',
  issued_qty INT NOT NULL DEFAULT 0 COMMENT '已发放数',
  status VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED/DISABLED',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status (status),
  KEY idx_scope (apply_scope)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='券模板';

-- 3.4.8 用户券
CREATE TABLE IF NOT EXISTS th_biz_coupon (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  coupon_no VARCHAR(32) NOT NULL COMMENT '券码',
  template_id BIGINT UNSIGNED NOT NULL COMMENT '模板 ID',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '持有账号',
  coupon_type VARCHAR(16) NOT NULL COMMENT '冗余类型',
  face_value BIGINT DEFAULT NULL COMMENT '面额（分）',
  discount_rate DECIMAL(4,2) DEFAULT NULL COMMENT '折扣率',
  threshold_amount BIGINT NOT NULL DEFAULT 0 COMMENT '门槛（分）',
  valid_from DATETIME NOT NULL COMMENT '生效时间',
  valid_to DATETIME NOT NULL COMMENT '失效时间',
  status VARCHAR(16) NOT NULL DEFAULT 'UNUSED' COMMENT '状态：UNUSED/LOCKED/USED/EXPIRED/VOID',
  locked_order_no VARCHAR(32) DEFAULT NULL COMMENT '锁定的订单号',
  used_at DATETIME DEFAULT NULL COMMENT '使用时间',
  source VARCHAR(16) DEFAULT NULL COMMENT '来源：RECHARGE/ISSUE/ACTIVITY/CLAIM/REGISTER/INVITE',
  biz_ref_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务关联ID（邀请奖励为新用户账号ID）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_template_account (template_id, account_id),
  UNIQUE KEY uk_coupon_no (coupon_no),
  KEY idx_account_status (account_id, status, valid_to),
  KEY idx_template (template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户券实例';

-- 3.4.9 交易补偿队列
CREATE TABLE IF NOT EXISTS th_trade_compensation (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  biz_no VARCHAR(64) NOT NULL COMMENT '业务单号（订单号、报名号等）',
  type VARCHAR(32) NOT NULL COMMENT '补偿类型：ASSET_GRANT/TERM_GENERATE/COMMISSION/RECHARGE',
  payload JSON DEFAULT NULL COMMENT '补偿参数',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/DONE/FAILED',
  retry_count INT NOT NULL DEFAULT 0 COMMENT '重试次数',
  last_error VARCHAR(1000) DEFAULT NULL COMMENT '最近错误',
  last_retry_at DATETIME DEFAULT NULL COMMENT '最近重试时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_biz_type (biz_no, type),
  KEY idx_status_retry (status, retry_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易补偿队列';

-- =====================================================================
-- 3.5 权益域
-- =====================================================================

-- 3.5.1 权益账户
CREATE TABLE IF NOT EXISTS th_ast_account (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '持有账号',
  asset_type VARCHAR(16) NOT NULL COMMENT '类型：CARD/MONTHLY/SINGLE',
  product_id BIGINT UNSIGNED DEFAULT NULL COMMENT '商品定义',
  product_name VARCHAR(64) NOT NULL COMMENT '名称快照',
  total_qty INT NOT NULL COMMENT '总次数；MONTHLY 为 0',
  remain_qty INT NOT NULL DEFAULT 0 COMMENT '可用次数（不含冻结）',
  frozen_qty INT NOT NULL DEFAULT 0 COMMENT '冻结次数',
  used_qty INT NOT NULL DEFAULT 0 COMMENT '已核销次数',
  valid_from DATETIME DEFAULT NULL COMMENT '生效时间',
  valid_to DATETIME DEFAULT NULL COMMENT '失效时间；MONTHLY 为到期日 23:59:59',
  daily_limit INT DEFAULT NULL COMMENT '月卡每日上限快照',
  source_order_no VARCHAR(32) DEFAULT NULL COMMENT '来源订单号',
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/USED_UP/EXPIRED/REFUNDED',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_account_status (account_id, status, valid_to),
  KEY idx_order (source_order_no),
  KEY idx_type_status (asset_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权益账户';

-- 3.5.2 权益冻结单
CREATE TABLE IF NOT EXISTS th_ast_freeze (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  asset_id BIGINT UNSIGNED NOT NULL COMMENT '权益账户',
  biz_type VARCHAR(32) NOT NULL COMMENT '业务类型：BOOKING/TERM_BOOKING',
  biz_id BIGINT UNSIGNED NOT NULL COMMENT '业务 ID',
  qty INT NOT NULL DEFAULT 1 COMMENT '冻结次数，恒为 1',
  status VARCHAR(16) NOT NULL DEFAULT 'FROZEN' COMMENT '状态：FROZEN/SETTLED/RELEASED',
  settled_at DATETIME DEFAULT NULL COMMENT '结算时间',
  released_at DATETIME DEFAULT NULL COMMENT '释放时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_biz (biz_type, biz_id),
  KEY idx_asset_status (asset_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权益冻结单';

-- 3.5.3 权益流水（仅 INSERT）
CREATE TABLE IF NOT EXISTS th_ast_flow (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  asset_id BIGINT UNSIGNED NOT NULL COMMENT '权益账户',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号（冗余）',
  flow_type VARCHAR(24) NOT NULL COMMENT '流水类型：FREEZE/SETTLE/RELEASE/REVERSE/EXPIRE/MANUAL_ADD/MANUAL_DEDUCT/REFUND',
  change_qty INT NOT NULL COMMENT '可用次数净变动（正增负减）',
  before_qty INT NOT NULL COMMENT '变动前可用次数',
  after_qty INT NOT NULL COMMENT '变动后可用次数',
  biz_type VARCHAR(32) DEFAULT NULL COMMENT '业务类型',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务 ID',
  reverse_of BIGINT UNSIGNED DEFAULT NULL COMMENT '反向流水指向的原流水 ID',
  operator_id BIGINT UNSIGNED DEFAULT NULL COMMENT '操作人（手动操作时）',
  reason VARCHAR(255) DEFAULT NULL COMMENT '原因（手动操作必填）',
  idem_key VARCHAR(160) NOT NULL COMMENT '幂等键',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_idem (idem_key),
  KEY idx_asset_time (asset_id, created_at),
  KEY idx_account_time (account_id, created_at),
  KEY idx_biz (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权益流水';

-- 3.5.4 月卡日用量
CREATE TABLE IF NOT EXISTS th_ast_monthly_usage (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  asset_id BIGINT UNSIGNED NOT NULL COMMENT '月卡权益账户',
  session_date DATE NOT NULL COMMENT '课程日期（非预约提交日）',
  used_qty INT NOT NULL DEFAULT 0 COMMENT '当日已占节数',
  limit_qty INT NOT NULL COMMENT '当日上限快照',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_asset_date (asset_id, session_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='月卡日用量';

-- 3.5.5 账户余额
CREATE TABLE IF NOT EXISTS th_ast_balance (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  balance BIGINT NOT NULL DEFAULT 0 COMMENT '可用余额（分）',
  total_recharge BIGINT NOT NULL DEFAULT 0 COMMENT '累计充值（分）',
  total_consume BIGINT NOT NULL DEFAULT 0 COMMENT '累计消费（分）',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_account (account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账户余额';

-- 3.5.6 余额流水
CREATE TABLE IF NOT EXISTS th_ast_balance_flow (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  flow_type VARCHAR(16) NOT NULL COMMENT '流水类型：RECHARGE/CONSUME/REFUND/GIFT/MANUAL',
  change_amount BIGINT NOT NULL COMMENT '变动金额（正增负减，分）',
  before_amount BIGINT NOT NULL COMMENT '变动前余额（分）',
  after_amount BIGINT NOT NULL COMMENT '变动后余额（分）',
  biz_type VARCHAR(32) DEFAULT NULL COMMENT '业务类型',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务 ID',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  idem_key VARCHAR(128) NOT NULL COMMENT '幂等键',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_idem (idem_key),
  KEY idx_account_time (account_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='余额流水';

-- =====================================================================
-- 3.6 团购与分销域
-- =====================================================================

-- 3.6.1 团购活动
CREATE TABLE IF NOT EXISTS th_biz_groupbuy_activity (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  community_id BIGINT UNSIGNED NOT NULL COMMENT '社区',
  name VARCHAR(64) NOT NULL COMMENT '商品名称',
  cover_url VARCHAR(512) DEFAULT NULL COMMENT '封面',
  detail TEXT COMMENT '详情',
  mode VARCHAR(16) NOT NULL COMMENT '模式：GROUP/SINGLE/BOTH',
  group_price BIGINT NOT NULL COMMENT '拼团价（分）',
  single_price BIGINT DEFAULT NULL COMMENT '单品价（分）',
  group_size INT DEFAULT NULL COMMENT '成团人数（2~5）',
  deadline_hours INT DEFAULT NULL COMMENT '成团时限（24/48）',
  pickup_point VARCHAR(255) NOT NULL COMMENT '自提点地址',
  pickup_community_id BIGINT UNSIGNED NOT NULL COMMENT '自提社区',
  stock INT NOT NULL DEFAULT 0 COMMENT '库存',
  locked_stock INT NOT NULL DEFAULT 0 COMMENT '锁定库存',
  sold INT NOT NULL DEFAULT 0 COMMENT '已售',
  coupon_flag TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许用券',
  balance_flag TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许余额抵扣',
  status VARCHAR(16) NOT NULL DEFAULT 'ON_SALE' COMMENT '状态：ON_SALE/OFF_SALE/SOLD_OUT',
  start_at DATETIME DEFAULT NULL COMMENT '开始时间',
  end_at DATETIME DEFAULT NULL COMMENT '结束时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_community_status (community_id, status),
  KEY idx_end_at (end_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='团购活动';

-- 3.6.2 拼团实例
CREATE TABLE IF NOT EXISTS th_biz_groupbuy_group (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  group_no VARCHAR(32) NOT NULL COMMENT '团号',
  activity_id BIGINT UNSIGNED NOT NULL COMMENT '活动',
  leader_account_id BIGINT UNSIGNED NOT NULL COMMENT '团长',
  required_size INT NOT NULL COMMENT '成团人数',
  joined_size INT NOT NULL DEFAULT 0 COMMENT '已参团人数',
  status VARCHAR(16) NOT NULL DEFAULT 'GROUPING' COMMENT '状态：GROUPING/SUCCESS/FAILED',
  expire_at DATETIME NOT NULL COMMENT '成团截止时间',
  success_at DATETIME DEFAULT NULL COMMENT '成团时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_group_no (group_no),
  KEY idx_activity_status (activity_id, status),
  KEY idx_expire (expire_at, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='拼团实例';

-- 3.6.3 团购订单
CREATE TABLE IF NOT EXISTS th_biz_groupbuy_order (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  order_no VARCHAR(32) NOT NULL COMMENT '单号',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '下单账号',
  activity_id BIGINT UNSIGNED NOT NULL COMMENT '活动',
  group_id BIGINT UNSIGNED DEFAULT NULL COMMENT '拼团实例（单品为空）',
  mode VARCHAR(16) NOT NULL COMMENT '模式：GROUP/SINGLE',
  qty INT NOT NULL DEFAULT 1 COMMENT '数量',
  goods_amount BIGINT NOT NULL COMMENT '商品金额（分）',
  coupon_discount BIGINT NOT NULL DEFAULT 0 COMMENT '券抵扣（分）',
  balance_deduct BIGINT NOT NULL DEFAULT 0 COMMENT '余额抵扣（分）',
  pay_amount BIGINT NOT NULL COMMENT '实付（分）',
  pickup_point VARCHAR(255) NOT NULL COMMENT '自提点快照',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING_GROUP' COMMENT '状态：PENDING_GROUP/WAIT_PICKUP/COMPLETED/AFTER_SALE/REFUNDED',
  pickup_at DATETIME DEFAULT NULL COMMENT '自提核销时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_account_status (account_id, status),
  KEY idx_group (group_id),
  KEY idx_activity (activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='团购订单';

-- 3.6.4 分销员
CREATE TABLE IF NOT EXISTS th_biz_distributor (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账号',
  real_name VARCHAR(32) DEFAULT NULL COMMENT '姓名',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号（脱敏）',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/ACTIVE/REJECTED/DISABLED',
  apply_reason VARCHAR(255) DEFAULT NULL COMMENT '申请理由',
  audit_by BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人',
  audit_at DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
  poster_url VARCHAR(512) DEFAULT NULL COMMENT '专属海报',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_account (account_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分销员';

-- 3.6.5 分销关系
CREATE TABLE IF NOT EXISTS th_biz_dist_relation (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  buyer_id BIGINT UNSIGNED NOT NULL COMMENT '下级（买家）',
  distributor_id BIGINT UNSIGNED NOT NULL COMMENT '上级（分销员账号 ID）',
  bind_order_no VARCHAR(32) DEFAULT NULL COMMENT '首次有效订单号',
  bind_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_buyer (buyer_id),
  KEY idx_distributor (distributor_id, bind_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分销关系（永久绑定不可更换）';

-- 3.6.6 佣金
CREATE TABLE IF NOT EXISTS th_biz_commission (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  order_id BIGINT UNSIGNED NOT NULL COMMENT '来源订单',
  order_no VARCHAR(32) NOT NULL COMMENT '订单号（冗余）',
  distributor_id BIGINT UNSIGNED NOT NULL COMMENT '分销员账号 ID',
  buyer_id BIGINT UNSIGNED NOT NULL COMMENT '买家',
  base_amount BIGINT NOT NULL COMMENT '佣金基数（分）= 实付 - 运费 - 券抵扣',
  rate DECIMAL(5,4) NOT NULL COMMENT '比例快照',
  amount BIGINT NOT NULL COMMENT '佣金金额（分，向下取整）',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/SETTLEABLE/WITHDRAWING/WITHDRAWN/INVALID',
  settle_at DATETIME DEFAULT NULL COMMENT '转可提现时间',
  invalid_reason VARCHAR(255) DEFAULT NULL COMMENT '失效原因',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_dist (order_id, distributor_id),
  KEY idx_dist_status (distributor_id, status),
  KEY idx_settle (settle_at, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='佣金';

-- 3.6.7 提现申请
CREATE TABLE IF NOT EXISTS th_biz_withdraw_apply (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  apply_no VARCHAR(32) NOT NULL COMMENT '申请单号',
  distributor_id BIGINT UNSIGNED NOT NULL COMMENT '分销员账号 ID',
  amount BIGINT NOT NULL COMMENT '申请金额（分）',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED/PAID',
  channel_remark VARCHAR(255) DEFAULT NULL COMMENT '收款方式备注（线下打款用）',
  audit_by BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人',
  audit_at DATETIME DEFAULT NULL COMMENT '审核时间',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
  paid_at DATETIME DEFAULT NULL COMMENT '打款完成时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_apply_no (apply_no),
  KEY idx_dist_status (distributor_id, status),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='提现申请';

-- =====================================================================
-- 3.7 消息、采集与统计域
-- =====================================================================

-- 3.7.1 消息模板
CREATE TABLE IF NOT EXISTS th_msg_template (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  event_code VARCHAR(48) NOT NULL COMMENT '事件编码',
  name VARCHAR(64) NOT NULL COMMENT '模板名称',
  wx_template_id VARCHAR(64) DEFAULT NULL COMMENT '微信模板 ID',
  title VARCHAR(64) NOT NULL COMMENT '端内消息标题',
  content_tpl VARCHAR(500) NOT NULL COMMENT '内容模板，{var} 占位',
  jump_url VARCHAR(255) DEFAULT NULL COMMENT '跳转地址模板',
  receiver_role VARCHAR(16) NOT NULL COMMENT '接收角色：STUDENT/TEACHER/DISTRIBUTOR',
  channel VARCHAR(16) NOT NULL DEFAULT 'BOTH' COMMENT '渠道：IN_APP/SUBSCRIBE/BOTH',
  enabled_flag TINYINT(1) NOT NULL DEFAULT 1 COMMENT '开关',
  audit_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '审核状态：APPROVED/PENDING',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 逻辑删除后允许重建同事件码模板，唯一性由应用层查重保证
  KEY idx_event_code (event_code),
  KEY idx_enabled (enabled_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息模板与开关';

-- 3.7.2 端内消息
CREATE TABLE IF NOT EXISTS th_msg_message (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  receiver_id BIGINT UNSIGNED NOT NULL COMMENT '接收账号',
  msg_type VARCHAR(16) NOT NULL COMMENT '消息类型：SYSTEM/COLLECT/REPLY',
  event_code VARCHAR(48) DEFAULT NULL COMMENT '事件编码',
  title VARCHAR(64) NOT NULL COMMENT '标题',
  content VARCHAR(1000) NOT NULL COMMENT '内容',
  jump_url VARCHAR(255) DEFAULT NULL COMMENT '跳转地址',
  biz_type VARCHAR(32) DEFAULT NULL COMMENT '业务类型',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务 ID',
  read_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  read_at DATETIME DEFAULT NULL COMMENT '阅读时间',
  dedupe_key VARCHAR(128) NOT NULL COMMENT '去重键 {event_code}:{biz_id}:{receiver_id}',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_dedupe (dedupe_key),
  KEY idx_receiver_read (receiver_id, read_flag, created_at),
  KEY idx_receiver_time (receiver_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='端内消息';

-- 3.7.3 订阅消息发送日志
CREATE TABLE IF NOT EXISTS th_msg_send_log (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  msg_key VARCHAR(160) NOT NULL COMMENT '唯一键',
  receiver_id BIGINT UNSIGNED NOT NULL COMMENT '接收账号',
  openid VARCHAR(64) DEFAULT NULL COMMENT '接收 openid（脱敏存储）',
  event_code VARCHAR(48) NOT NULL COMMENT '事件',
  wx_template_id VARCHAR(64) DEFAULT NULL COMMENT '模板',
  payload JSON DEFAULT NULL COMMENT '发送参数',
  status VARCHAR(16) NOT NULL COMMENT '状态：SUCCESS/FAIL/SKIP',
  fail_reason VARCHAR(255) DEFAULT NULL COMMENT '失败原因',
  retry_count INT NOT NULL DEFAULT 0 COMMENT '重试次数',
  sent_at DATETIME DEFAULT NULL COMMENT '发送时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_msg_key (msg_key),
  KEY idx_status_retry (status, retry_count),
  KEY idx_receiver (receiver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订阅消息发送日志';

-- 3.7.3+ 消息主表（公告/消息统一模型，替代 th_msg_message；配套补丁：桐花社区-消息中心重构.sql）
CREATE TABLE IF NOT EXISTS th_msg_info (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键（雪花ID）',
  msg_type VARCHAR(16) NOT NULL COMMENT '信息类型：NOTICE公告/MESSAGE消息',
  title VARCHAR(200) NOT NULL COMMENT '标题',
  content LONGTEXT DEFAULT NULL COMMENT '详情（富文本）',
  scope_type VARCHAR(16) NOT NULL DEFAULT 'USERS' COMMENT '发送范围：ALL全部居民/COMMUNITY指定社区/USERS指定居民',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '社区ID（scope_type=COMMUNITY 时必填）',
  important_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否重要信息（同范围内仅一条，展示在首页跑马灯）',
  top_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶（可多条）',
  send_time DATETIME DEFAULT NULL COMMENT '定时发送时间（空为立即发布）',
  publish_time DATETIME DEFAULT NULL COMMENT '实际发布时间',
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT草稿/PENDING待发布/PUBLISHED已发布/REVOKED已撤回',
  biz_type VARCHAR(32) DEFAULT NULL COMMENT '业务类型（个人系统消息使用，如 COUPON）',
  biz_id BIGINT UNSIGNED DEFAULT NULL COMMENT '业务ID',
  jump_url VARCHAR(255) DEFAULT NULL COMMENT '跳转地址（小程序页面路径）',
  dedupe_key VARCHAR(128) DEFAULT NULL COMMENT '个人系统消息去重键 {event}:{biz_id}:{account_id}',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 个人系统消息删除后允许同事件重发，唯一性由应用层查重保证
  KEY idx_dedupe (dedupe_key),
  KEY idx_status_send (status, send_time),
  KEY idx_community (community_id),
  KEY idx_publish (status, publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息主表（公告/消息）';

-- 3.7.3+ 消息接收记录表（id 自增仅为兼容 SQL 迁移；应用写入仍使用雪花ID）
CREATE TABLE IF NOT EXISTS th_msg_info_receiver (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  message_id BIGINT UNSIGNED NOT NULL COMMENT '消息ID',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '接收居民账号ID',
  read_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  read_at DATETIME DEFAULT NULL COMMENT '阅读时间',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_msg_account (message_id, account_id),
  KEY idx_account_read (account_id, read_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息接收记录';

-- 3.7.4 需求采集活动
CREATE TABLE IF NOT EXISTS th_biz_collect_activity (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '社区；NULL 为全部',
  title VARCHAR(64) NOT NULL COMMENT '标题',
  intro TEXT COMMENT '说明',
  collect_type VARCHAR(16) NOT NULL COMMENT '类型：COMPLAINT/SUGGESTION/COURSE/SERVICE/ACTIVITY',
  image_limit INT DEFAULT NULL COMMENT '图片数量上限',
  deadline DATETIME NOT NULL COMMENT '截止时间',
  status VARCHAR(16) NOT NULL DEFAULT 'ONGOING' COMMENT '状态：ONGOING/CLOSED',
  published_by BIGINT UNSIGNED DEFAULT NULL COMMENT '发布人',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_status_deadline (status, deadline),
  KEY idx_community (community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='需求采集活动';

-- 3.7.5 采集提交与回复
CREATE TABLE IF NOT EXISTS th_biz_collect_submit (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  activity_id BIGINT UNSIGNED DEFAULT NULL COMMENT '采集活动；NULL 为通用投诉建议',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '提交人',
  submit_type VARCHAR(16) NOT NULL COMMENT '提交类型（同活动类型）',
  title VARCHAR(64) NOT NULL COMMENT '标题',
  content VARCHAR(2000) NOT NULL COMMENT '内容',
  images JSON DEFAULT NULL COMMENT '图片地址数组',
  status VARCHAR(16) NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态：SUBMITTED/REPLIED/ADOPTED',
  reply_content VARCHAR(1000) DEFAULT NULL COMMENT '回复内容',
  reply_by BIGINT UNSIGNED DEFAULT NULL COMMENT '回复人',
  reply_at DATETIME DEFAULT NULL COMMENT '回复时间',
  adopt_course_id BIGINT UNSIGNED DEFAULT NULL COMMENT '采纳后关联生成的课程',
  notified_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '开课通知是否已发',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_account_status (account_id, status),
  KEY idx_activity_status (activity_id, status),
  KEY idx_type_status (submit_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='采集提交与回复';

-- 3.7.6 经营日报
-- 注意：community_id 为 NULL 表示全站，MySQL 唯一索引允许多个 NULL，
--       如需严格防重，可将全站统计落为 0 或改为应用层校验。
CREATE TABLE IF NOT EXISTS th_biz_stat_daily (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  stat_date DATE NOT NULL COMMENT '统计日期（T-1）',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '社区；NULL 为全站',
  revenue_amount BIGINT NOT NULL DEFAULT 0 COMMENT '营收（分）',
  refund_amount BIGINT NOT NULL DEFAULT 0 COMMENT '退款（分）',
  order_count INT NOT NULL DEFAULT 0 COMMENT '订单数',
  booking_count INT NOT NULL DEFAULT 0 COMMENT '预约数（已预约 + 已完成）',
  checkin_count INT NOT NULL DEFAULT 0 COMMENT '核销数',
  new_account_count INT NOT NULL DEFAULT 0 COMMENT '新增注册数',
  commission_amount BIGINT NOT NULL DEFAULT 0 COMMENT '佣金（分）',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 日报行可被删除后由统计任务重建，唯一性由应用层 select-then-write 保证
  KEY idx_date_community (stat_date, community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='经营日报';

-- 3.7.7 公益服务日报
CREATE TABLE IF NOT EXISTS th_biz_stat_public_daily (
  id BIGINT UNSIGNED NOT NULL COMMENT '主键',
  stat_date DATE NOT NULL COMMENT '统计日期',
  community_id BIGINT UNSIGNED DEFAULT NULL COMMENT '社区；NULL 为全站',
  public_session_count INT NOT NULL DEFAULT 0 COMMENT '公益场次',
  public_person_count INT NOT NULL DEFAULT 0 COMMENT '服务人次',
  public_hours INT NOT NULL DEFAULT 0 COMMENT '公益课时（按时段时长累计，分钟）',
  feedback_amount BIGINT DEFAULT NULL COMMENT '反哺金（分），可手工登记',
  del_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  -- 日报行可被删除后由统计任务重建，唯一性由应用层 select-then-write 保证
  KEY idx_date_community (stat_date, community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公益服务日报';

-- =====================================================================
-- 存量库变更脚本（逻辑删除与唯一键兼容，已在上方建表语句中同步更新）
-- =====================================================================
-- 1. 场地时段键生成列：删除（del_flag=1）的课次同样释放场地时段
ALTER TABLE th_biz_course_session
  MODIFY COLUMN slot_key VARCHAR(32) GENERATED ALWAYS AS (
    CASE WHEN status IN ('OPEN','FULL') AND del_flag = 0
         THEN CONCAT(session_date, '#', start_time)
         ELSE NULL END
  ) STORED COMMENT '生成列：场地在读时段键，取消或删除后自动释放';
-- 2. 以下表支持逻辑删除后按原自然键重建，唯一键降级为普通索引，唯一性由应用层查重保证
ALTER TABLE th_sys_community DROP INDEX uk_community_code, ADD KEY idx_community_code (community_code);
ALTER TABLE th_sys_community DROP INDEX uk_name, ADD KEY idx_name (name);
ALTER TABLE th_sys_teacher DROP INDEX uk_account, ADD KEY idx_account (account_id);
ALTER TABLE th_biz_config_param DROP INDEX uk_param_key, ADD KEY idx_param_key (param_key);
ALTER TABLE th_msg_template DROP INDEX uk_event_code, ADD KEY idx_event_code (event_code);
ALTER TABLE th_msg_info DROP INDEX uk_dedupe, ADD KEY idx_dedupe (dedupe_key);
ALTER TABLE th_biz_stat_daily DROP INDEX uk_date_community, ADD KEY idx_date_community (stat_date, community_id);
ALTER TABLE th_biz_stat_public_daily DROP INDEX uk_date_community, ADD KEY idx_date_community (stat_date, community_id);

-- =====================================================================
-- 脚本结束：共 46 张表
-- =====================================================================
