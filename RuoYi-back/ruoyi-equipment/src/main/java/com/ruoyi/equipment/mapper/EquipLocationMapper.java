package com.ruoyi.equipment.mapper;

import java.util.List;
import com.ruoyi.equipment.domain.EquipLocation;

/**
 * 设备位置 Mapper 接口
 *
 * @author ruoyi
 */
public interface EquipLocationMapper
{
    /** 条件查询位置列表 */
    public List<EquipLocation> selectLocationList(EquipLocation location);

    /** 按主键查询 */
    public EquipLocation selectLocationById(Long locationId);

    /** 按位置码查询（扫码定位） */
    public EquipLocation selectLocationByCode(String locationCode);

    /** 校验位置码唯一 */
    public EquipLocation checkLocationCodeUnique(String locationCode);

    /** 查询子位置数量 */
    public int selectChildrenCount(Long locationId);

    /** 新增位置 */
    public int insertLocation(EquipLocation location);

    /** 修改位置 */
    public int updateLocation(EquipLocation location);

    /** 批量删除位置（逻辑删除） */
    public int deleteLocationByIds(Long[] locationIds);

    /** 查询全部位置（用于建树与下拉） */
    public List<EquipLocation> selectLocationAll();
}
