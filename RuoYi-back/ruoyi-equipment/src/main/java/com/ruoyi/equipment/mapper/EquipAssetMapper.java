package com.ruoyi.equipment.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.equipment.domain.EquipAsset;

/**
 * 设备资产 Mapper 接口
 *
 * @author ruoyi
 */
public interface EquipAssetMapper
{
    /** 条件查询资产列表 */
    public List<EquipAsset> selectEquipAssetList(EquipAsset equipAsset);

    /** 按主键查询 */
    public EquipAsset selectEquipAssetById(Long assetId);

    /** 按扫码内容查询（兼容 主编号 / 全码 / 主+子拼接 三种写法） */
    public EquipAsset selectEquipAssetByCode(String code);

    /** 按资产编号全码批量查询（二维码标签打印） */
    public List<EquipAsset> selectByAssetNos(@Param("list") List<String> assetNos);

    /** 批量 SAP 同步（on duplicate key 只刷新 sap_* 列，不动本地字段） */
    public int batchSyncFromSap(@Param("list") List<EquipAsset> list);

    /** 单条新增 */
    public int insertEquipAsset(EquipAsset equipAsset);

    /** 更新本地维护字段 */
    public int updateEquipAsset(EquipAsset equipAsset);

    /** 扫码核对后回写位置与核对状态 */
    public int updateCheckResult(EquipAsset equipAsset);

    /** 点检完成后回写最近点检时间与结果，异常时设备置为待修 */
    public int updateInspectResult(@Param("assetId") Long assetId, @Param("result") String result);

    /** 工单完工后恢复设备运行状态 */
    public int updateDevStatus(@Param("assetId") Long assetId, @Param("devStatus") String devStatus);

    /** 批量标记盘亏（任务结束后对未扫资产打标） */
    public int markMissing(@Param("list") List<Long> assetIds, @Param("taskId") Long taskId);

    /** 按位置统计资产台数 */
    public int countByLocationId(Long locationId);

    /** 按工厂与范围统计计划台数 */
    public int countPlanAssets(EquipAsset equipAsset);

    /** 查询任务范围内未盘点的资产（盘亏清单） */
    public List<EquipAsset> selectUncheckedByTask(@Param("taskId") Long taskId, @Param("plant") String plant);

    /** 台账总览统计（总量 / 已定位 / 已核对 / 盘亏 / 位置不符） */
    public java.util.Map<String, Object> selectAssetStats();

    /** 工厂下拉取值 */
    public List<String> selectPlantOptions();

    /** 保管部门下拉取值（编码 + 名称） */
    public List<java.util.Map<String, Object>> selectDeptOptions();

    /** 资产分类下拉取值（编码 + 名称） */
    public List<java.util.Map<String, Object>> selectClassOptions();
}
