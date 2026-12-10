package com.ruoyi.equipment.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.domain.EquipAsset;
import com.ruoyi.equipment.domain.EquipInspectItem;
import com.ruoyi.equipment.domain.EquipInspectRecord;
import com.ruoyi.equipment.domain.EquipLocation;
import com.ruoyi.equipment.domain.EquipRepairOrder;
import com.ruoyi.equipment.domain.vo.EquipInspectSubmitVo;
import com.ruoyi.equipment.domain.vo.EquipInspectVo;
import com.ruoyi.equipment.mapper.EquipAssetMapper;
import com.ruoyi.equipment.mapper.EquipInspectItemMapper;
import com.ruoyi.equipment.mapper.EquipInspectRecordMapper;
import com.ruoyi.equipment.mapper.EquipLocationMapper;
import com.ruoyi.equipment.mapper.EquipRepairOrderMapper;
import com.ruoyi.equipment.service.IEquipInspectService;

/**
 * 设备点检 服务层实现
 *
 * 核心规则：
 * 1) 点检项解析优先级：单台设备 > 资产分类 > 通用；
 * 2) 任一项异常（勾选异常 / 数值越界）即判整单异常，自动派生维修工单；
 * 3) 同一设备存在未关闭工单时不再重复派单，只关联最新一次点检。
 *
 * @author ruoyi
 */
@Service
public class EquipInspectServiceImpl implements IEquipInspectService
{
    @Autowired
    private EquipAssetMapper assetMapper;

    @Autowired
    private EquipLocationMapper locationMapper;

    @Autowired
    private EquipInspectItemMapper itemMapper;

    @Autowired
    private EquipInspectRecordMapper recordMapper;

    @Autowired
    private EquipRepairOrderMapper orderMapper;

    // ==================== 点检标准 ====================

    @Override
    public List<EquipInspectItem> selectItemList(EquipInspectItem item)
    {
        return itemMapper.selectItemList(item);
    }

    @Override
    public EquipInspectItem selectItemById(Long itemId)
    {
        return itemMapper.selectItemById(itemId);
    }

    @Override
    public int insertItem(EquipInspectItem item)
    {
        if (StringUtils.isEmpty(item.getScopeType()))
        {
            item.setScopeType("2");
        }
        if (StringUtils.isEmpty(item.getInputType()))
        {
            item.setInputType("0");
        }
        if (item.getSortOrder() == null)
        {
            item.setSortOrder(0);
        }
        if ("3".equals(item.getScopeType()) && StringUtils.isEmpty(item.getScopeLabel()))
        {
            item.setScopeLabel("通用（全部点检设备）");
        }
        return itemMapper.insertItem(item);
    }

    @Override
    public int updateItem(EquipInspectItem item)
    {
        return itemMapper.updateItem(item);
    }

    @Override
    public int deleteItem(Long[] itemIds)
    {
        return itemMapper.deleteItemByIds(itemIds);
    }

    @Override
    @Transactional
    public int importItems(List<EquipInspectItem> list, String operName)
    {
        int rows = 0;
        for (EquipInspectItem item : list)
        {
            if (StringUtils.isEmpty(item.getItemZh()))
            {
                continue;
            }
            item.setItemId(null);
            item.setCreateBy(operName);
            item.setDelFlag("0");
            item.setScopeType(normalizeScope(item.getScopeType()));
            item.setInputType(normalizeInput(item.getInputType()));
            item.setStatus(normalizeStatus(item.getStatus()));
            insertItem(item);
            rows++;
        }
        return rows;
    }

    /** Excel 导入兼容：既接受编码 1/2/3，也接受中文名称（老模板） */
    private String normalizeScope(String value)
    {
        if (StringUtils.isEmpty(value))
        {
            return "3";
        }
        String v = value.trim();
        if ("单台设备".equals(v))
        {
            return "1";
        }
        if ("按资产分类".equals(v) || "资产分类".equals(v))
        {
            return "2";
        }
        if ("通用".equals(v) || v.contains("通用"))
        {
            return "3";
        }
        return v;
    }

    private String normalizeInput(String value)
    {
        if (StringUtils.isEmpty(value))
        {
            return "0";
        }
        String v = value.trim();
        if (v.contains("勾选") || v.contains("状态"))
        {
            return "0";
        }
        if (v.contains("数值"))
        {
            return "1";
        }
        return v;
    }

    private String normalizeStatus(String value)
    {
        if (StringUtils.isEmpty(value))
        {
            return "0";
        }
        String v = value.trim();
        if (v.contains("启用"))
        {
            return "0";
        }
        if (v.contains("停用"))
        {
            return "1";
        }
        return v;
    }

    // ==================== 扫码点检 ====================

    @Override
    public EquipInspectVo getDeviceView(String code)
    {
        EquipInspectVo vo = new EquipInspectVo();
        vo.setCode(code);
        if (StringUtils.isEmpty(code))
        {
            vo.setMessage("扫码内容为空");
            return vo;
        }
        EquipAsset asset = assetMapper.selectEquipAssetByCode(code.trim());
        if (asset == null)
        {
            vo.setMessage("台账中未找到该设备编号，请确认标签或先在 PC 端导入台账");
            return vo;
        }
        fillAsset(vo, asset);
        vo.setItems(resolveItems(asset));

        EquipInspectRecord last = recordMapper.selectLastByAsset(asset.getAssetNo());
        if (last != null)
        {
            vo.setLastInspectTime(last.getCheckTime());
            vo.setLastInspectResult(last.getResult());
        }
        EquipRepairOrder open = orderMapper.selectOpenByAsset(asset.getAssetNo());
        if (open != null)
        {
            vo.setOpenOrderNo(open.getOrderNo());
            vo.setOpenOrderStatus(open.getStatus());
        }
        vo.setFound(Boolean.TRUE);
        vo.setMessage(vo.getItems().isEmpty()
                ? "该设备尚未配置点检标准，可联系设备管理员补充"
                : "查询成功");
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EquipInspectVo submitInspect(EquipInspectSubmitVo vo, String operator, String terminal)
    {
        if (vo == null || StringUtils.isEmpty(vo.getAssetNo()))
        {
            throw new ServiceException("设备编号为空，请重新扫码");
        }
        EquipAsset asset = assetMapper.selectEquipAssetByCode(vo.getAssetNo().trim());
        if (asset == null)
        {
            throw new ServiceException("台账中未找到该设备编号：" + vo.getAssetNo());
        }
        List<EquipInspectItem> items = resolveItems(asset);
        if (items.isEmpty())
        {
            throw new ServiceException("该设备尚未维护点检标准，请先在 PC 端【点检标准】中配置");
        }

        Map<Long, EquipInspectSubmitVo.Answer> answerMap = new LinkedHashMap<>();
        if (vo.getAnswers() != null)
        {
            for (EquipInspectSubmitVo.Answer a : vo.getAnswers())
            {
                if (a != null && a.getItemId() != null)
                {
                    answerMap.put(a.getItemId(), a);
                }
            }
        }

        List<Map<String, Object>> details = new ArrayList<>();
        List<String> abnormalNames = new ArrayList<>();
        int abnormalCount = 0;

        for (EquipInspectItem item : items)
        {
            EquipInspectSubmitVo.Answer answer = answerMap.get(item.getItemId());
            if (answer == null)
            {
                throw new ServiceException("请完成点检项：" + item.getItemZh());
            }
            boolean numeric = "1".equals(item.getInputType());
            boolean abnormal;
            BigDecimal value = answer.getValue();
            String result;

            if (numeric)
            {
                if (value == null)
                {
                    throw new ServiceException("请填写数值：" + item.getItemZh());
                }
                abnormal = (item.getMinVal() != null && value.compareTo(item.getMinVal()) < 0)
                        || (item.getMaxVal() != null && value.compareTo(item.getMaxVal()) > 0);
                result = abnormal ? "1" : "0";
            }
            else
            {
                result = "1".equals(answer.getResult()) ? "1" : "0";
                abnormal = "1".equals(result);
            }

            if (abnormal)
            {
                abnormalCount++;
                abnormalNames.add(item.getItemZh());
            }

            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("itemId", item.getItemId());
            detail.put("itemZh", item.getItemZh());
            detail.put("itemEn", item.getItemEn());
            detail.put("itemVi", item.getItemVi());
            detail.put("inputType", item.getInputType());
            detail.put("unit", item.getUnit());
            detail.put("value", value);
            detail.put("minVal", item.getMinVal());
            detail.put("maxVal", item.getMaxVal());
            detail.put("result", result);
            details.add(detail);
        }

        String photos = "";
        if (vo.getPhotos() != null)
        {
            photos = vo.getPhotos().stream()
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.joining(","));
        }
        if (photos.length() > 1000)
        {
            photos = photos.substring(0, 1000);
        }

        EquipLocation scanLoc = StringUtils.isNotEmpty(vo.getLocationCode())
                ? locationMapper.selectLocationByCode(vo.getLocationCode().trim()) : null;
        Long locId = scanLoc != null ? scanLoc.getLocationId() : asset.getLocationId();
        String locCode = scanLoc != null ? scanLoc.getLocationCode() : asset.getLocationCode();
        String locPath = scanLoc != null ? buildPath(scanLoc)
                : (StringUtils.isNotEmpty(asset.getLocationName()) ? asset.getLocationName() : "");

        String result = abnormalCount > 0 ? "1" : "0";

        EquipInspectRecord record = new EquipInspectRecord();
        record.setRecordNo(nextNo("DJ"));
        record.setAssetId(asset.getAssetId());
        record.setAssetNo(asset.getAssetNo());
        record.setAssetName(asset.getAssetDesc());
        record.setLocationId(locId);
        record.setLocationCode(locCode);
        record.setLocationPath(locPath);
        record.setInspector(operator);
        record.setResult(result);
        record.setItemCount(items.size());
        record.setAbnormalCount(abnormalCount);
        record.setDetailJson(JSON.toJSONString(details));
        record.setPhotoUrls(photos);
        record.setRemark(vo.getRemark());
        record.setTerminal(terminal != null && terminal.length() > 64 ? terminal.substring(0, 64) : terminal);
        record.setCreateBy(operator);
        recordMapper.insertRecord(record);

        String orderNo = null;
        if (abnormalCount > 0)
        {
            EquipRepairOrder open = orderMapper.selectOpenByAsset(asset.getAssetNo());
            if (open != null)
            {
                orderNo = open.getOrderNo();
                recordMapper.updateOrderId(record.getRecordId(), open.getOrderId());
            }
            else
            {
                EquipRepairOrder order = new EquipRepairOrder();
                order.setOrderNo(nextNo("WX"));
                order.setAssetId(asset.getAssetId());
                order.setAssetNo(asset.getAssetNo());
                order.setAssetName(asset.getAssetDesc());
                order.setLocationId(locId);
                order.setLocationPath(locPath);
                order.setRecordId(record.getRecordId());
                order.setFaultDesc(buildFaultDesc(abnormalNames, vo.getRemark()));
                order.setBeforePhotos(photos);
                order.setReporter(operator);
                order.setRemark("由点检单 " + record.getRecordNo() + " 自动派生");
                order.setCreateBy(operator);
                orderMapper.insertOrder(order);
                recordMapper.updateOrderId(record.getRecordId(), order.getOrderId());
                orderNo = order.getOrderNo();
            }
        }

        // 回写设备：最近点检结果；异常时 dev_status 置为待修
        assetMapper.updateInspectResult(asset.getAssetId(), result);

        EquipInspectVo out = new EquipInspectVo();
        fillAsset(out, asset);
        out.setFound(Boolean.TRUE);
        out.setItems(items);
        out.setRecordNo(record.getRecordNo());
        out.setOrderNo(orderNo);
        out.setLastInspectTime(new Date());
        out.setLastInspectResult(result);
        out.setDevStatus(result.equals("0") ? "0" : "1");
        out.setMessage(abnormalCount > 0
                ? "点检完成：发现 " + abnormalCount + " 项异常，已生成维修工单 " + orderNo
                : "点检完成：全部正常");
        return out;
    }

    // ==================== 点检记录 ====================

    @Override
    public List<EquipInspectRecord> selectRecordList(EquipInspectRecord record)
    {
        return recordMapper.selectRecordList(record);
    }

    @Override
    public EquipInspectRecord selectRecordById(Long recordId)
    {
        return recordMapper.selectRecordById(recordId);
    }

    @Override
    public Map<String, Object> getStats()
    {
        return recordMapper.selectStats();
    }

    // ==================== 内部方法 ====================

    /**
     * 解析设备应做的点检项：单台设备 > 资产分类 > 通用
     */
    private List<EquipInspectItem> resolveItems(EquipAsset asset)
    {
        List<EquipInspectItem> items = itemMapper.selectItemsByScope("1", asset.getAssetNo());
        if (items.isEmpty() && StringUtils.isNotEmpty(asset.getAssetClass()))
        {
            items = itemMapper.selectItemsByScope("2", asset.getAssetClass());
        }
        if (items.isEmpty())
        {
            items = itemMapper.selectItemsByScope("3", "");
        }
        return items;
    }

    private void fillAsset(EquipInspectVo vo, EquipAsset asset)
    {
        vo.setAssetId(asset.getAssetId());
        vo.setAssetNo(asset.getAssetNo());
        vo.setAssetDesc(asset.getAssetDesc());
        vo.setNameEn(asset.getNameEn());
        vo.setNameVi(asset.getNameVi());
        vo.setModelSpec(asset.getModelSpec());
        vo.setAssetClassName(asset.getAssetClassName());
        vo.setPlant(asset.getPlant());
        vo.setKeeperName(asset.getKeeperName());
        vo.setKeeperDeptName(asset.getKeeperDeptName());
        vo.setStatusDesc(asset.getStatusDesc());
        vo.setDevStatus(asset.getDevStatus());
        vo.setInspectFlag(asset.getInspectFlag());
        vo.setLocationId(asset.getLocationId());
        vo.setLocationCode(asset.getLocationCode());
        if (asset.getLocationId() != null)
        {
            EquipLocation loc = locationMapper.selectLocationById(asset.getLocationId());
            if (loc != null)
            {
                vo.setLocationPath(buildPath(loc));
            }
        }
        if (StringUtils.isEmpty(vo.getLocationPath()))
        {
            vo.setLocationPath(StringUtils.isNotEmpty(asset.getSapLocationName())
                    ? "（SAP 登记位置：" + asset.getSapLocationName() + "）" : "");
        }
    }

    private String buildPath(EquipLocation loc)
    {
        List<String> names = new ArrayList<>();
        if (StringUtils.isNotEmpty(loc.getAncestors()))
        {
            for (String idStr : loc.getAncestors().split(","))
            {
                String s = idStr.trim();
                if (s.isEmpty() || "0".equals(s))
                {
                    continue;
                }
                try
                {
                    EquipLocation parent = locationMapper.selectLocationById(Long.valueOf(s));
                    if (parent != null && StringUtils.isNotEmpty(parent.getLocationName()))
                    {
                        names.add(parent.getLocationName());
                    }
                }
                catch (NumberFormatException ignored)
                {
                    // 祖级脏数据直接跳过
                }
            }
        }
        names.add(loc.getLocationName());
        return String.join(" / ", names);
    }

    private String buildFaultDesc(List<String> abnormalNames, String remark)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("点检异常：").append(String.join("、", abnormalNames));
        if (StringUtils.isNotEmpty(remark))
        {
            sb.append("；现场说明：").append(remark);
        }
        String desc = sb.toString();
        return desc.length() > 500 ? desc.substring(0, 500) : desc;
    }

    /** 业务单号：前缀 + 秒级时间 + 三位随机，配合唯一索引兜底 */
    private String nextNo(String prefix)
    {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        return prefix + time + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }
}
