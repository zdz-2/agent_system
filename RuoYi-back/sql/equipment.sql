-- ----------------------------
-- 设备资产盘点系统 建表脚本
-- 数据库：TE_equipment
-- 说明：equip_asset 字段分为 sap_*（SAP 同步镜像，只读）与本地维护字段
--       月度导入只刷新 sap_* 列，绝不覆盖 location_id / last_check_* 等本地字段
-- ----------------------------

-- ----------------------------
-- 1、位置库（树形，位置二维码内容 = location_code）
-- ----------------------------
drop table if exists equip_location;
create table equip_location (
  location_id     bigint(20)      not null auto_increment    comment '位置ID',
  parent_id       bigint(20)      default 0                  comment '父位置ID',
  ancestors       varchar(255)    default ''                 comment '祖级列表',
  location_code   varchar(64)     not null                   comment '位置码（二维码内容）',
  location_name   varchar(128)    default ''                 comment '位置名称',
  location_type   char(1)         default '4'                comment '类型（1厂区 2楼栋 3楼层 4区域/线体 5工位/机架）',
  order_num       int(4)          default 0                  comment '显示顺序',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag        char(1)         default '0'                comment '删除标志（0存在 2删除）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (location_id),
  unique key uk_location_code (location_code)
) engine=innodb auto_increment=100 comment = '设备位置库';

-- ----------------------------
-- 2、资产台账（SAP 固定资产 + 本地盘点字段）
-- ----------------------------
drop table if exists equip_asset;
create table equip_asset (
  asset_id          bigint(20)      not null auto_increment   comment '资产ID',
  main_no           varchar(32)     not null                  comment '资产主编号(SAP)',
  sub_no            varchar(16)     not null default '0000'   comment '资产子编号(SAP)',
  asset_no          varchar(48)     not null                  comment '资产编号全码(主+子)，扫码主键',
  company_code      varchar(16)     default ''                comment '公司代码',
  company_name      varchar(128)    default ''                comment '公司名称',
  asset_class       varchar(16)     default ''                comment '资产分类编码',
  asset_class_name  varchar(64)     default ''                comment '资产分类名称',
  asset_desc        varchar(500)    default ''                comment '资产描述',
  model_spec        varchar(255)    default ''                comment '型号规格',
  serial_no         varchar(128)    default ''                comment '序列号/发票号',
  purchase_type     varchar(32)     default ''                comment '资产购买类型',
  plant             varchar(16)     default ''                comment '工厂',
  cost_center       varchar(32)     default ''                comment '成本中心',
  cost_center_name  varchar(128)    default ''                comment '成本中心名称',
  keeper_dept       varchar(32)     default ''                comment '责任成本中心(保管部门)',
  keeper_dept_name  varchar(128)    default ''                comment '保管部门名称',
  keeper_name       varchar(64)     default ''                comment '保管人姓名',
  status_desc       varchar(32)     default ''                comment '资产状态描述(SAP)',
  quantity          decimal(18,4)   default null              comment '数量',
  unit              varchar(16)     default ''                comment '计量单位',
  capital_date      date                                      comment '资产资本化日期',
  original_value    decimal(18,2)   default null              comment '购置成本',
  sap_location_code varchar(64)     default ''                comment '资产位置编码(SAP)',
  sap_location_name varchar(128)    default ''                comment '位置名称(SAP)',
  sap_room          varchar(64)     default ''                comment '室(房间)(SAP)',
  sap_sync_time     datetime                                  comment 'SAP同步时间',
  location_id       bigint(20)      default null              comment '精细位置ID(本系统)',
  check_status      char(1)         default '0'               comment '核对状态（0未核对 1已核对 2盘亏 3位置不符）',
  last_check_time   datetime                                  comment '最后核对时间',
  last_check_by     varchar(64)     default ''                comment '最后核对人',
  last_check_task   bigint(20)      default null              comment '最后核对任务ID',
  del_flag          char(1)         default '0'                comment '删除标志（0存在 2删除）',
  create_by         varchar(64)     default ''                comment '创建者',
  create_time       datetime                                  comment '创建时间',
  update_by         varchar(64)     default ''                comment '更新者',
  update_time       datetime                                  comment '更新时间',
  remark            varchar(500)    default null              comment '备注',
  primary key (asset_id),
  unique key uk_asset_main_sub (main_no, sub_no),
  key idx_asset_no (asset_no),
  key idx_location_id (location_id),
  key idx_plant (plant),
  key idx_asset_class (asset_class)
) engine=innodb auto_increment=10000 comment = '设备资产台账';

-- ----------------------------
-- 3、盘点任务
-- ----------------------------
drop table if exists equip_check_task;
create table equip_check_task (
  task_id         bigint(20)      not null auto_increment    comment '任务ID',
  task_no         varchar(32)     not null                   comment '任务编号',
  task_name       varchar(128)    default ''                 comment '任务名称',
  plant           varchar(16)     default ''                 comment '盘点工厂(空=全部)',
  scope_type      char(1)         default '1'                comment '范围类型（1全量 2按位置 3按部门）',
  scope_value     varchar(500)    default ''                 comment '范围取值(位置ID串/部门编码串)',
  start_time      datetime                                   comment '开始时间',
  end_time        datetime                                   comment '结束时间',
  status          char(1)         default '0'                comment '状态（0待开始 1进行中 2已完成 3已关闭）',
  plan_count      int(11)         default 0                  comment '计划台数',
  scan_count      int(11)         default 0                  comment '已扫台数',
  diff_count      int(11)         default 0                  comment '差异台数',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (task_id),
  unique key uk_task_no (task_no)
) engine=innodb auto_increment=1000 comment = '设备盘点任务';

-- ----------------------------
-- 4、盘点记录（扫码流水与结论）
-- ----------------------------
drop table if exists equip_check_record;
create table equip_check_record (
  record_id          bigint(20)      not null auto_increment  comment '记录ID',
  task_id            bigint(20)      not null                comment '任务ID',
  asset_id           bigint(20)      default null            comment '资产ID(盘盈时为空)',
  asset_no           varchar(48)     not null                comment '扫描到的资产编号',
  scan_location_id   bigint(20)      default null            comment '扫描的位置ID',
  scan_location_code varchar(64)     default ''              comment '扫描的位置码',
  last_location_id   bigint(20)      default null            comment '扫码前的旧位置ID',
  scan_type          char(1)         default '1'             comment '扫描类型（1首次 2重复 3位置变更 4盘盈）',
  check_result       char(1)         default '1'             comment '核对结果（1正常 2位置不符 3待报废 4盘盈）',
  operator           varchar(64)     default ''              comment '操作人',
  scan_time          datetime                                comment '扫描时间',
  terminal           varchar(64)     default ''              comment '终端标识',
  remark             varchar(500)    default null            comment '备注',
  primary key (record_id),
  unique key uk_task_asset (task_id, asset_no),
  key idx_record_asset (asset_id),
  key idx_record_time (scan_time)
) engine=innodb auto_increment=10000 comment = '设备盘点记录';

-- ----------------------------
-- 5、菜单与权限
-- ----------------------------
delete from sys_menu where menu_id between 30000 and 30099;

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(30000, '设备资产盘点', 0, 8, 'equipment', null, null, '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', sysdate(), '设备资产盘点目录'),
(30001, '资产台账', 30000, 1, 'asset', 'equipment/asset/index', null, '', 1, 0, 'C', '0', '0', 'equipment:asset:list', 'list', 'admin', sysdate(), '资产台账菜单'),
(30002, '位置管理', 30000, 2, 'location', 'equipment/location/index', null, '', 1, 0, 'C', '0', '0', 'equipment:location:list', 'tree', 'admin', sysdate(), '位置库菜单'),
(30003, '盘点任务', 30000, 3, 'task', 'equipment/task/index', null, '', 1, 0, 'C', '0', '0', 'equipment:task:list', 'job', 'admin', sysdate(), '盘点任务菜单');

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(30010, '资产查询', 30001, 1, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:asset:query', '#', 'admin', sysdate(), ''),
(30011, '资产修改', 30001, 2, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:asset:edit', '#', 'admin', sysdate(), ''),
(30012, '资产导入', 30001, 3, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:asset:import', '#', 'admin', sysdate(), ''),
(30013, '资产导出', 30001, 4, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:asset:export', '#', 'admin', sysdate(), ''),
(30020, '位置查询', 30002, 1, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:location:query', '#', 'admin', sysdate(), ''),
(30021, '位置新增', 30002, 2, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:location:add', '#', 'admin', sysdate(), ''),
(30022, '位置修改', 30002, 3, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:location:edit', '#', 'admin', sysdate(), ''),
(30023, '位置删除', 30002, 4, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:location:remove', '#', 'admin', sysdate(), ''),
(30030, '任务查询', 30003, 1, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:task:query', '#', 'admin', sysdate(), ''),
(30031, '任务新增', 30003, 2, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:task:add', '#', 'admin', sysdate(), ''),
(30032, '任务修改', 30003, 3, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:task:edit', '#', 'admin', sysdate(), ''),
(30033, '任务删除', 30003, 4, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:task:remove', '#', 'admin', sysdate(), ''),
(30034, '任务导出', 30003, 5, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:task:export', '#', 'admin', sysdate(), '');
