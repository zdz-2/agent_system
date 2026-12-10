package com.ruoyi.equipment.service;

import java.util.List;
import com.ruoyi.equipment.domain.EquipAsset;

/**
 * 设备资产 服务层
 *
 * @author ruoyi
 */
public interface IEquipAssetService
{
    /** 条件查询资产列表 */
    public List<EquipAsset> selectEquipAssetList(EquipAsset equipAsset);

    /** 按主键查询 */
    public EquipAsset selectEquipAssetById(Long assetId);

    /** 按扫码内容查询 */
    public EquipAsset selectEquipAssetByCode(String code);

    /** 按资产编号全码批量查询（二维码标签打印用） */
    public List<EquipAsset> selectByAssetNos(List<String> assetNos);

    /** 更新本地维护字段（位置、备注等） */
    public int updateEquipAsset(EquipAsset equipAsset);

    /** 从 SAP 导出数据同步台账，返回同步条数 */
    public int syncFromSap(List<EquipAsset> list, String operName);

    /** 台账总览统计 */
    public java.util.Map<String, Object> getStats();

    /** 工厂 / 保管部门下拉选项 */
    public java.util.Map<String, Object> getOptions();
}
