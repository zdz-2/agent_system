package com.ruoyi.equipment.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.equipment.domain.EquipInspectItem;

/**
 * 点检标准项 Mapper
 *
 * @author ruoyi
 */
public interface EquipInspectItemMapper
{
    List<EquipInspectItem> selectItemList(EquipInspectItem item);

    EquipInspectItem selectItemById(Long itemId);

    /** 按适用范围取启用中的点检项 */
    List<EquipInspectItem> selectItemsByScope(@Param("scopeType") String scopeType, @Param("scopeValue") String scopeValue);

    int insertItem(EquipInspectItem item);

    int updateItem(EquipInspectItem item);

    int deleteItemByIds(Long[] itemIds);
}
