package com.ruoyi.equipment.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.equipment.domain.EquipRepairOrder;

/**
 * 设备维修工单 服务层
 *
 * @author ruoyi
 */
public interface IEquipRepairService
{
    List<EquipRepairOrder> selectOrderList(EquipRepairOrder order);

    EquipRepairOrder selectOrderById(Long orderId);

    /** 接单维修（0 待接单 -> 1 维修中） */
    int acceptOrder(Long orderId, String repairer);

    /** 完工（-> 2 已完工，并把设备恢复为正常） */
    int finishOrder(Long orderId, String solution, String afterPhotos, String repairer);

    Map<String, Object> getStats();
}
