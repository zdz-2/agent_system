# ruoyi-equipment 设备资产扫码盘点模块

在 RuoYi 3.9.2 骨架上新增的独立业务模块，不改动框架原生代码，升级 RuoYi 时不会冲突。

## 模块定位

解决"设备分散、台账只到楼栋/车间级、盘点靠电脑逐台录入"的问题：

- **扫码查**：扫资产二维码 → 返回该资产当前位置（精细位置 + 兜底的 SAP 粗位置）
- **扫码登记**：先扫位置码、再扫资产码 → 首次扫码即完成定位，之后每次盘点留痕
- **月度同步**：SAP 固定资产导出 xlsx 导入，只刷新 `sap_*` 镜像列，绝不覆盖本地采集的位置

## 数据模型（`sql/equipment.sql`）

| 表 | 用途 | 关键约束 |
| --- | --- | --- |
| `equip_location` | 位置树（厂区/楼栋/楼层/区域线体/工位） | `location_code` 唯一，即位置二维码内容 |
| `equip_asset` | 资产台账 | 主键 `(main_no, sub_no)`；`asset_no = 主编号-子编号` |
| `equip_check_task` | 盘点任务 | `task_no` 唯一，自动生成 `PD+时间戳` |
| `equip_check_record` | 扫码流水 | `(task_id, asset_no)` 唯一，防止重复扫 |

### 字段分区（核心约定）

- `sap_*`（含 `company_code`/`asset_desc`/`plant`/`status_desc` 等 SAP 导出字段）：**只读镜像**，月度导入整体刷新
- `location_id` / `check_status` / `last_check_time` / `last_check_by` / `last_check_task` / `remark`：**本地维护**，导入不覆盖

落点：`EquipAssetMapper.xml` 的 `batchSyncFromSap` 使用 `insert ... on duplicate key update`，更新列表里**只有 sap_* 列**。

## 接口

### 扫码接口（只校验登录态，不校验菜单权限，供小程序/PDA 使用）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/equipment/scan/query?code=` | 扫资产码查位置；兼容 `asset_no`、纯主编号、`主编号+子编号` 三种写法 |
| POST | `/equipment/scan/submit` | 提交盘点：`{taskId, locationCode, assetCode, terminal}` |
| POST | `/equipment/scan/confirm` | 确认位置变更：`{assetId, locationId}` |

扫码判定规则：

| 场景 | scanType | checkResult | 台账位置 |
| --- | --- | --- | --- |
| 首次扫（无历史位置） | 1 | 1 正常 | **写入**扫描位置 |
| 位置一致 | 1 | 1 正常 | 不变 |
| 位置不一致 | 3 | 2 位置不符 | **不自动改**，置 `check_status=3`，待管理员 confirm |
| 待报废资产 | 1/3 | 3 待报废 | 不改 |
| 台账无此编号 | 4 | 4 盘盈 | 只记流水 |
| 同任务重复扫 | — | — | 抛 `ServiceException` |

### 后台管理接口

- 资产台账 `/equipment/asset`：list / `{assetId}` / PUT / `POST /importData`（xlsx）
- 位置管理 `/equipment/location`：list / treeselect / `{id}` / `code/{code}` / 增改删
- 盘点任务 `/equipment/task`：list / `{id}` / `progress/{id}` / `record/list` / `unchecked/{id}` / `POST /finish/{id}`

## SAP 导入口径

- 表头按 `@Excel(name=...)` 匹配，91 列里取 22 列，多余列忽略
- 编号清洗：去空格/千分位、还原科学计数法、子编号补 4 位零（缺失按 `0000`）
- 分批 500 条 upsert；`导入` 返回值为**实际处理条数**（不是数据库影响行数）
- 计划台数统计排除「房屋及其建筑物」「土地使用权」

## 启用步骤

1. 执行 `sql/equipment.sql`（建 4 表 + 菜单 30000~30034）
2. 启动 `ruoyi-admin`（默认端口 32890，Redis 需可用）
3. 菜单「设备资产盘点」已挂在 admin 下；新角色需在「角色管理」勾选对应菜单与按钮权限

## 待办

- 前端页面 `equipment/asset/index`、`equipment/location/index`、`equipment/task/index` 尚未创建，菜单点击会 404
- 精细位置的编码规则（房间 / 线体 / 工位层级与位置码数量）待定
- 二维码实际编码内容待确认（纯主编号 / 主-子编号），`selectEquipAssetByCode` 已做兼容
