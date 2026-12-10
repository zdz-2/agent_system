package com.ruoyi.equipment.service.impl;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.domain.EquipRepairOrder;
import com.ruoyi.equipment.mapper.EquipAssetMapper;
import com.ruoyi.equipment.mapper.EquipRepairOrderMapper;
import com.ruoyi.equipment.service.IEquipRepairService;

/**
 * 设备维修工单 服务层实现
 *
 * @author ruoyi
 */
@Service
public class EquipRepairServiceImpl implements IEquipRepairService
{
    @Autowired
    private EquipRepairOrderMapper orderMapper;

    @Autowired
    private EquipAssetMapper assetMapper;

    @Override
    public List<EquipRepairOrder> selectOrderList(EquipRepairOrder order)
    {
        return orderMapper.selectOrderList(order);
    }

    @Override
    public EquipRepairOrder selectOrderById(Long orderId)
    {
        return orderMapper.selectOrderById(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int acceptOrder(Long orderId, String repairer)
    {
        EquipRepairOrder order = orderMapper.selectOrderById(orderId);
        if (order == null)
        {
            throw new ServiceException("工单不存在");
        }
        if (!"0".equals(order.getStatus()))
        {
            throw new ServiceException("该工单已被接单或已完工，请刷新后查看");
        }
        EquipRepairOrder update = new EquipRepairOrder();
        update.setOrderId(orderId);
        update.setRepairer(repairer);
        int rows = orderMapper.acceptOrder(update);
        if (rows == 0)
        {
            throw new ServiceException("接单失败，工单状态已被其他维修工变更");
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int finishOrder(Long orderId, String solution, String afterPhotos, String repairer)
    {
        EquipRepairOrder order = orderMapper.selectOrderById(orderId);
        if (order == null)
        {
            throw new ServiceException("工单不存在");
        }
        if ("2".equals(order.getStatus()))
        {
            throw new ServiceException("该工单已完工，请勿重复提交");
        }
        if (StringUtils.isEmpty(solution))
        {
            throw new ServiceException("请填写故障原因与维修对策");
        }
        EquipRepairOrder update = new EquipRepairOrder();
        update.setOrderId(orderId);
        update.setSolution(solution);
        update.setAfterPhotos(afterPhotos == null ? "" : afterPhotos);
        update.setRepairer(StringUtils.isNotEmpty(repairer) ? repairer
                : (StringUtils.isNotEmpty(order.getRepairer()) ? order.getRepairer() : ""));
        int rows = orderMapper.finishOrder(update);
        if (rows == 0)
        {
            throw new ServiceException("完工提交失败，工单状态已变更");
        }
        // 设备恢复为正常
        if (order.getAssetId() != null)
        {
            assetMapper.updateDevStatus(order.getAssetId(), "0");
        }
        return rows;
    }

    @Override
    public Map<String, Object> getStats()
    {
        return orderMapper.selectStats();
    }
}
