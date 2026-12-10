package com.ruoyi.equipment.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.domain.EquipAsset;
import com.ruoyi.equipment.mapper.EquipAssetMapper;
import com.ruoyi.equipment.service.IEquipAssetService;

/**
 * 设备资产 服务层实现
 *
 * @author ruoyi
 */
@Service
public class EquipAssetServiceImpl implements IEquipAssetService
{
    /** SAP 同步分批大小，避免单条 SQL 过大 */
    private static final int SYNC_BATCH = 500;

    @Autowired
    private EquipAssetMapper assetMapper;

    @Override
    public List<EquipAsset> selectEquipAssetList(EquipAsset equipAsset)
    {
        return assetMapper.selectEquipAssetList(equipAsset);
    }

    @Override
    public EquipAsset selectEquipAssetById(Long assetId)
    {
        return assetMapper.selectEquipAssetById(assetId);
    }

    @Override
    public EquipAsset selectEquipAssetByCode(String code)
    {
        if (StringUtils.isEmpty(code))
        {
            return null;
        }
        return assetMapper.selectEquipAssetByCode(code.trim());
    }

    @Override
    public List<EquipAsset> selectByAssetNos(List<String> assetNos)
    {
        if (assetNos == null || assetNos.isEmpty())
        {
            return new ArrayList<>();
        }
        return assetMapper.selectByAssetNos(assetNos);
    }

    @Override
    public int updateEquipAsset(EquipAsset equipAsset)
    {
        return assetMapper.updateEquipAsset(equipAsset);
    }

    /**
     * SAP 导出数据同步：
     * 1) 规整编号（去空格、还原科学计数法、子编号补零）
     * 2) 生成资产编号全码 asset_no = 主编号-子编号
     * 3) 分批 upsert，SQL 层只更新 sap_* 列，本地位置与核对字段不受影响
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncFromSap(List<EquipAsset> list, String operName)
    {
        if (list == null || list.isEmpty())
        {
            return 0;
        }
        // 注意：upsert 的返回值是数据库影响行数（命中更新记 2 行、无变化记 0 行），
        // 不能直接当作“同步条数”返回给前端，这里按实际处理条数统计。
        int processed = 0;
        List<EquipAsset> batch = new ArrayList<>(SYNC_BATCH);
        for (EquipAsset asset : list)
        {
            if (!normalize(asset, operName))
            {
                continue;
            }
            batch.add(asset);
            if (batch.size() >= SYNC_BATCH)
            {
                assetMapper.batchSyncFromSap(batch);
                processed += batch.size();
                batch.clear();
            }
        }
        if (!batch.isEmpty())
        {
            assetMapper.batchSyncFromSap(batch);
            processed += batch.size();
        }
        return processed;
    }

    @Override
    public Map<String, Object> getStats()
    {
        Map<String, Object> stats = assetMapper.selectAssetStats();
        if (stats == null)
        {
            stats = new HashMap<>();
        }
        // 空表时 sum(...) 返回 null，统一补 0，避免前端拿到 null 参与除法
        stats.putIfAbsent("total", 0);
        for (String key : new String[] { "located", "checked", "missing", "mismatch", "sapLocated" })
        {
            stats.putIfAbsent(key, 0);
        }
        long total = ((Number) stats.get("total")).longValue();
        long located = ((Number) stats.get("located")).longValue();
        stats.put("locatedRate", total == 0 ? 0 : Math.round(located * 10000.0 / total) / 100.0);
        return stats;
    }

    @Override
    public Map<String, Object> getOptions()
    {
        Map<String, Object> options = new HashMap<>();
        options.put("plants", assetMapper.selectPlantOptions());
        options.put("depts", assetMapper.selectDeptOptions());
        options.put("classes", assetMapper.selectClassOptions());
        return options;
    }

    /**
     * 规整单条资产，编号缺失则跳过
     */
    private boolean normalize(EquipAsset asset, String operName)
    {
        String mainNo = cleanNo(asset.getMainNo());
        if (StringUtils.isEmpty(mainNo))
        {
            return false;
        }
        StringBuilder subNo = new StringBuilder(cleanNo(asset.getSubNo()));
        if (StringUtils.isEmpty(subNo.toString()))
        {
            subNo = new StringBuilder("0000");
        }
        while (subNo.length() < 4)
        {
            subNo.insert(0, "0");
        }
        asset.setMainNo(mainNo);
        asset.setSubNo(subNo.toString());
        asset.setAssetNo(mainNo + "-" + subNo);
        asset.setCreateBy(operName);

        // 新导入的设备按分类默认判定是否纳入点检：列管资产、房屋土地、电脑办公不参与
        if (StringUtils.isEmpty(asset.getInspectFlag()))
        {
            asset.setInspectFlag(isInspectable(asset.getAssetClassName()) ? "1" : "0");
        }

        if (StringUtils.isEmpty(asset.getCompanyCode())) { asset.setCompanyCode(""); }
        if (asset.getQuantity() == null) { asset.setQuantity(BigDecimal.ONE); }
        return true;
    }

    /**
     * 是否纳入点检：生产类设备参与，低值列管资产、房屋土地、IT 办公设备不参与
     */
    private boolean isInspectable(String assetClassName)
    {
        if (StringUtils.isEmpty(assetClassName))
        {
            return false;
        }
        String name = assetClassName.trim();
        for (String exclude : new String[] { "列管资产", "房屋", "土地使用权", "电脑设备", "办公设备" })
        {
            if (name.contains(exclude))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * 清洗编号：去空格、去千分位、还原 Excel 科学计数法
     */
    private String cleanNo(String raw)
    {
        if (StringUtils.isEmpty(raw))
        {
            return "";
        }
        String s = raw.trim().replace(",", "").replace(" ", "");
        if (s.endsWith(".0"))
        {
            s = s.substring(0, s.length() - 2);
        }
        if (s.contains("E") || s.contains("e"))
        {
            try
            {
                s = new BigDecimal(s).toPlainString();
            }
            catch (NumberFormatException ignored)
            {
                // 保留原值，交由人工核对
            }
        }
        return s;
    }
}
