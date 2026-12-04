package com.ruoyi.equipment.service;

import java.util.List;
import com.ruoyi.equipment.domain.EquipLocation;

/**
 * 设备位置 服务层
 *
 * @author ruoyi
 */
public interface IEquipLocationService
{
    /** 条件查询位置列表 */
    public List<EquipLocation> selectLocationList(EquipLocation location);

    /** 查询位置树结构 */
    public List<EquipLocation> selectLocationTree(EquipLocation location);

    /** 按主键查询 */
    public EquipLocation selectLocationById(Long locationId);

    /** 按位置码查询 */
    public EquipLocation selectLocationByCode(String locationCode);

    /** 校验位置码是否唯一 */
    public boolean checkLocationCodeUnique(EquipLocation location);

    /** 新增位置 */
    public int insertLocation(EquipLocation location);

    /** 修改位置 */
    public int updateLocation(EquipLocation location);

    /** 批量删除位置 */
    public int deleteLocationByIds(Long[] locationIds, String operName);
}
