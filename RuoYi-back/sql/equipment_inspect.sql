-- ----------------------------
-- 设备点检与维修 建表脚本（在 equipment.sql 之后执行，只执行一次）
-- 数据库：TE_equipment
-- 设计约定：
--   1) 与盘点并存，共用 equip_asset 一套设备主数据，业务关联键统一为 asset_no
--   2) 点检侧统一用 inspect 词根，避免与盘点侧 equip_check_* 语义冲突
--   3) 设备运行状态 dev_status 与盘点核对状态 check_status 是两个维度，分列存放
-- ----------------------------

-- ----------------------------
-- 0、设备台账扩展列
-- ----------------------------
alter table equip_asset
  add column name_en             varchar(500)  default ''    comment '设备名称(英文)' after asset_desc,
  add column name_vi             varchar(500)  default ''    comment '设备名称(越南语)' after name_en,
  add column dev_status          char(1)       default '0'   comment '设备运行状态（0正常 1待修/维修中 2停用）' after check_status,
  add column inspect_flag        char(1)       default '0'   comment '是否纳入点检（0否 1是，线体设备默认纳入）' after dev_status,
  add column last_inspect_time   datetime                    comment '最近点检时间' after inspect_flag,
  add column last_inspect_result char(1)       default null  comment '最近点检结果（0正常 1异常）' after last_inspect_time;

-- 线体设备默认纳入点检：机器/检测/生产辅助/其它/运输/模具（含二手），共 8 类
-- 列管资产、电脑办公、房屋与土地不参与点检，仅做台账与盘点
update equip_asset set inspect_flag = '1'
 where asset_class in ('00001603','00001692','00001609','00001604','00001612','00001693','00001605','00001606');

-- ----------------------------
-- 1、点检标准项
--    scope_type 1=单台设备(scope_value=asset_no)
--              2=按资产分类(scope_value=asset_class)
--              3=通用(全部纳入点检的设备)
-- ----------------------------
drop table if exists eq_inspect_item;
create table eq_inspect_item (
  item_id          bigint(20)      not null auto_increment    comment '点检项ID',
  scope_type       char(1)         default '2'                comment '适用范围（1单台设备 2按资产分类 3通用）',
  scope_value      varchar(64)     default ''                 comment '范围取值（asset_no / asset_class）',
  scope_label      varchar(128)    default ''                 comment '范围显示名（设备描述或分类名称）',
  item_zh          varchar(255)    not null                   comment '点检项目(中文)',
  item_en          varchar(255)    default ''                 comment '点检项目(英文)',
  item_vi          varchar(255)    default ''                 comment '点检项目(越南语)',
  input_type       char(1)         default '0'                comment '录入类型（0状态勾选 1数值录入）',
  unit             varchar(32)     default ''                 comment '单位（数值项，如 ℃ / bar）',
  min_val          decimal(10,2)   default null               comment '正常最小值',
  max_val          decimal(10,2)   default null               comment '正常最大值',
  sort_order       int(4)          default 0                  comment '显示顺序',
  status           char(1)         default '0'                comment '状态（0启用 1停用）',
  del_flag         char(1)         default '0'                comment '删除标志（0存在 2删除）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (item_id),
  key idx_item_scope (scope_type, scope_value)
) engine=innodb auto_increment=1000 comment = '设备点检标准项';

-- ----------------------------
-- 2、点检执行记录
-- ----------------------------
drop table if exists eq_inspect_record;
create table eq_inspect_record (
  record_id        bigint(20)      not null auto_increment    comment '点检记录ID',
  record_no        varchar(32)     not null                   comment '点检单号',
  asset_id         bigint(20)      default null               comment '资产ID',
  asset_no         varchar(48)     not null                   comment '资产编号全码',
  asset_name       varchar(500)    default ''                 comment '设备名称快照(中文)',
  location_id      bigint(20)      default null               comment '点检时的精细位置ID',
  location_code    varchar(64)     default ''                 comment '点检时的位置码',
  location_path    varchar(255)    default ''                 comment '点检时的位置全路径',
  inspector        varchar(64)     default ''                 comment '点检人',
  check_time       datetime                                   comment '点检时间',
  result           char(1)         default '0'                comment '点检结论（0正常 1异常）',
  item_count       int(11)         default 0                  comment '点检项总数',
  abnormal_count   int(11)         default 0                  comment '异常项数',
  detail_json      text                                       comment '点检项明细快照(JSON)',
  photo_urls       varchar(1024)   default ''                 comment '现场照片(相对路径，逗号分隔)',
  remark           varchar(500)    default null               comment '备注',
  order_id         bigint(20)      default null               comment '自动派生的维修工单ID',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  primary key (record_id),
  unique key uk_inspect_no (record_no),
  key idx_inspect_asset_time (asset_no, check_time),
  key idx_inspect_order (order_id)
) engine=innodb auto_increment=10000 comment = '设备点检记录';

-- ----------------------------
-- 3、维修工单
-- ----------------------------
drop table if exists eq_repair_order;
create table eq_repair_order (
  order_id         bigint(20)      not null auto_increment    comment '工单ID',
  order_no         varchar(32)     not null                   comment '维修工单号',
  asset_id         bigint(20)      default null               comment '资产ID',
  asset_no         varchar(48)     not null                   comment '故障设备编号',
  asset_name       varchar(500)    default ''                 comment '设备名称快照(中文)',
  location_id      bigint(20)      default null               comment '位置ID',
  location_path    varchar(255)    default ''                 comment '位置全路径',
  record_id        bigint(20)      default null               comment '关联异常点检记录ID',
  fault_desc       varchar(512)    not null                   comment '故障描述',
  before_photos    varchar(1024)   default ''                 comment '故障现场照片',
  reporter         varchar(64)     default ''                 comment '报修人',
  report_time      datetime                                   comment '报修时间',
  repairer         varchar(64)     default ''                 comment '维修人',
  accept_time      datetime                                   comment '接单时间',
  solution         varchar(512)    default ''                 comment '故障原因与维修对策',
  after_photos     varchar(1024)   default ''                 comment '维修完工照片',
  status           char(1)         default '0'                comment '工单状态（0待接单 1维修中 2已完工）',
  finish_time      datetime                                   comment '完工时间',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (order_id),
  unique key uk_order_no (order_no),
  key idx_order_asset (asset_no),
  key idx_order_status (status)
) engine=innodb auto_increment=1000 comment = '设备维修工单';

-- ----------------------------
-- 4、菜单与权限
-- ----------------------------
delete from sys_menu where menu_id between 30100 and 30199;

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(30100, '设备点检与维修', 0, 1, 'equipment-inspect', null, null, '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', sysdate(), '设备点检与维修目录'),
(30101, '点检标准', 30100, 1, 'inspect-item', 'equipment/inspect/item/index', null, '', 1, 0, 'C', '0', '0', 'equipment:inspectItem:list', 'edit', 'admin', sysdate(), '点检标准项维护'),
(30102, '点检记录', 30100, 2, 'inspect-record', 'equipment/inspect/record/index', null, '', 1, 0, 'C', '0', '0', 'equipment:inspectRecord:list', 'documentation', 'admin', sysdate(), '点检执行记录'),
(30103, '维修工单', 30100, 3, 'repair', 'equipment/repair/index', null, '', 1, 0, 'C', '0', '0', 'equipment:repair:list', 'build', 'admin', sysdate(), '设备维修工单');

insert into sys_menu(menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(30110, '点检查询', 30101, 1, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:inspectItem:query', '#', 'admin', sysdate(), ''),
(30111, '点检新增', 30101, 2, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:inspectItem:add', '#', 'admin', sysdate(), ''),
(30112, '点检修改', 30101, 3, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:inspectItem:edit', '#', 'admin', sysdate(), ''),
(30113, '点检删除', 30101, 4, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:inspectItem:remove', '#', 'admin', sysdate(), ''),
(30120, '记录查询', 30102, 1, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:inspectRecord:query', '#', 'admin', sysdate(), ''),
(30121, '记录导出', 30102, 2, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:inspectRecord:export', '#', 'admin', sysdate(), ''),
(30130, '工单查询', 30103, 1, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:repair:query', '#', 'admin', sysdate(), ''),
(30131, '工单接单', 30103, 2, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:repair:accept', '#', 'admin', sysdate(), ''),
(30132, '工单完工', 30103, 3, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:repair:finish', '#', 'admin', sysdate(), ''),
(30133, '工单导出', 30103, 4, '', null, null, '', 1, 0, 'F', '0', '0', 'equipment:repair:export', '#', 'admin', sysdate(), '');
