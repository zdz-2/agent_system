package com.ruoyi.equipment.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.equipment.domain.EquipRepairOrder;

/**
 * 维修工单 Mapper
 *
 * @author ruoyi
 */
public interface EquipRepairOrderMapper
{
    List<EquipRepairOrder> selectOrderList(EquipRepairOrder order);

    EquipRepairOrder selectOrderById(Long orderId);

    /** 设备当前未关闭的工单（0待接单 / 1维修中） */
    EquipRepairOrder selectOpenByAsset(String assetNo);

    int insertOrder(EquipRepairOrder order);

    int acceptOrder(EquipRepairOrder order);

    int finishOrder(EquipRepairOrder order);

    Map<String, Object> selectStats();
}
