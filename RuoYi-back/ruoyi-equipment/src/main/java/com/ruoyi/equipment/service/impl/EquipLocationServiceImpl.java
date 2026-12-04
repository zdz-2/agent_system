package com.ruoyi.equipment.service.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.domain.EquipLocation;
import com.ruoyi.equipment.mapper.EquipLocationMapper;
import com.ruoyi.equipment.service.IEquipLocationService;

/**
 * 设备位置 服务层实现
 *
 * @author ruoyi
 */
@Service
public class EquipLocationServiceImpl implements IEquipLocationService
{
    @Autowired
    private EquipLocationMapper locationMapper;

    @Override
    public List<EquipLocation> selectLocationList(EquipLocation location)
    {
        return locationMapper.selectLocationList(location);
    }

    @Override
    public List<EquipLocation> selectLocationTree(EquipLocation location)
    {
        List<EquipLocation> list = locationMapper.selectLocationList(location);
        return buildTree(list, 0L);
    }

    /**
     * 由平铺列表构建树。顶级以 parentId = 0 为根。
     */
    private List<EquipLocation> buildTree(List<EquipLocation> list, Long rootParentId)
    {
        List<EquipLocation> roots = new ArrayList<>();
        List<EquipLocation> nodes = new ArrayList<>(list);
        for (EquipLocation node : nodes)
        {
            Long pid = node.getParentId() == null ? 0L : node.getParentId();
            if (pid.equals(rootParentId))
            {
                roots.add(node);
            }
        }
        for (EquipLocation root : roots)
        {
            fillChildren(root, nodes);
        }
        return roots;
    }

    private void fillChildren(EquipLocation parent, List<EquipLocation> nodes)
    {
        List<EquipLocation> children = nodes.stream()
                .filter(n -> parent.getLocationId().equals(n.getParentId()))
                .collect(Collectors.toList());
        if (!children.isEmpty())
        {
            parent.setChildren(children);
            for (EquipLocation c : children)
            {
                fillChildren(c, nodes);
            }
        }
    }

    @Override
    public EquipLocation selectLocationById(Long locationId)
    {
        return locationMapper.selectLocationById(locationId);
    }

    @Override
    public EquipLocation selectLocationByCode(String locationCode)
    {
        return locationMapper.selectLocationByCode(locationCode);
    }

    @Override
    public boolean checkLocationCodeUnique(EquipLocation location)
    {
        Long locationId = location.getLocationId() == null ? -1L : location.getLocationId();
        EquipLocation info = locationMapper.checkLocationCodeUnique(location.getLocationCode());
        if (StringUtils.isNotNull(info) && !info.getLocationId().equals(locationId))
        {
            return false;
        }
        return true;
    }

    @Override
    public int insertLocation(EquipLocation location)
    {
        location.setAncestors(buildAncestors(location.getParentId()));
        return locationMapper.insertLocation(location);
    }

    @Override
    public int updateLocation(EquipLocation location)
    {
        location.setAncestors(buildAncestors(location.getParentId()));
        return locationMapper.updateLocation(location);
    }

    @Override
    public int deleteLocationByIds(Long[] locationIds, String operName)
    {
        for (Long locationId : locationIds)
        {
            if (locationMapper.selectChildrenCount(locationId) > 0)
            {
                throw new ServiceException("存在下级位置，不允许删除");
            }
        }
        return locationMapper.deleteLocationByIds(locationIds);
    }

    /**
     * 计算祖级列表，形如 0,100,1001
     */
    private String buildAncestors(Long parentId)
    {
        if (parentId == null || parentId == 0L)
        {
            return "0";
        }
        EquipLocation parent = locationMapper.selectLocationById(parentId);
        if (parent == null)
        {
            throw new ServiceException("上级位置不存在");
        }
        return parent.getAncestors() + "," + parentId;
    }
}
