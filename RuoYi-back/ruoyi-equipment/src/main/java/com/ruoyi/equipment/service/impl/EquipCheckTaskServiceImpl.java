package com.ruoyi.equipment.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.domain.EquipAsset;
import com.ruoyi.equipment.domain.EquipCheckRecord;
import com.ruoyi.equipment.domain.EquipCheckTask;
import com.ruoyi.equipment.mapper.EquipAssetMapper;
import com.ruoyi.equipment.mapper.EquipCheckRecordMapper;
import com.ruoyi.equipment.mapper.EquipCheckTaskMapper;
import com.ruoyi.equipment.service.IEquipCheckTaskService;

/**
 * 设备盘点任务 服务层实现
 *
 * @author ruoyi
 */
@Service
public class EquipCheckTaskServiceImpl implements IEquipCheckTaskService
{
    @Autowired
    private EquipCheckTaskMapper taskMapper;

    @Autowired
    private EquipCheckRecordMapper recordMapper;

    @Autowired
    private EquipAssetMapper assetMapper;

    @Override
    public List<EquipCheckTask> selectTaskList(EquipCheckTask task)
    {
        return taskMapper.selectTaskList(task);
    }

    @Override
    public EquipCheckTask selectTaskById(Long taskId)
    {
        return taskMapper.selectTaskById(taskId);
    }

    @Override
    public List<EquipCheckRecord> selectRecordList(EquipCheckRecord record)
    {
        return recordMapper.selectRecordList(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertTask(EquipCheckTask task)
    {
        if (StringUtils.isEmpty(task.getTaskNo()))
        {
            task.setTaskNo("PD" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()));
        }
        if (StringUtils.isEmpty(task.getStatus()))
        {
            task.setStatus("0");
        }
        task.setPlanCount(countPlan(task));
        return taskMapper.insertTask(task);
    }

    /**
     * 按范围类型统计计划台数
     */
    private int countPlan(EquipCheckTask task)
    {
        String scopeType = StringUtils.isEmpty(task.getScopeType()) ? "1" : task.getScopeType();
        if ("2".equals(scopeType))
        {
            List<Long> ids = new ArrayList<>();
            for (String s : split(task.getScopeValue()))
            {
                try
                {
                    ids.add(Long.valueOf(s));
                }
                catch (NumberFormatException ignored)
                {
                    // 忽略非法位置ID
                }
            }
            return ids.isEmpty() ? 0 : taskMapper.countPlanByLocationIds(ids);
        }
        if ("3".equals(scopeType))
        {
            List<String> depts = split(task.getScopeValue());
            return depts.isEmpty() ? 0 : taskMapper.countPlanByDepts(depts);
        }
        return taskMapper.countPlanByPlant(task.getPlant());
    }

    private List<String> split(String value)
    {
        List<String> result = new ArrayList<>();
        if (StringUtils.isEmpty(value))
        {
            return result;
        }
        for (String s : value.split(","))
        {
            String t = s.trim();
            if (!t.isEmpty())
            {
                result.add(t);
            }
        }
        return result;
    }

    @Override
    public int updateTask(EquipCheckTask task)
    {
        return taskMapper.updateTask(task);
    }

    @Override
    public int deleteTaskByIds(Long[] taskIds, String operName)
    {
        return taskMapper.deleteTaskByIds(taskIds);
    }

    @Override
    public Map<String, Object> selectTaskProgress(Long taskId)
    {
        Map<String, Object> result = new HashMap<>();
        EquipCheckTask task = taskMapper.selectTaskById(taskId);
        if (task == null)
        {
            result.put("exists", false);
            return result;
        }
        int plan = task.getPlanCount() == null ? 0 : task.getPlanCount();
        int scan = recordMapper.countScanByTask(taskId);
        int diff = recordMapper.countDiffByTask(taskId);
        result.put("exists", true);
        result.put("taskId", taskId);
        result.put("taskNo", task.getTaskNo());
        result.put("taskName", task.getTaskName());
        result.put("status", task.getStatus());
        result.put("planCount", plan);
        result.put("scanCount", scan);
        result.put("diffCount", diff);
        result.put("unscannedCount", Math.max(plan - scan, 0));
        result.put("rate", plan == 0 ? 0 : Math.round(scan * 10000.0 / plan) / 100.0);
        return result;
    }

    @Override
    public List<EquipAsset> selectUncheckedAssets(Long taskId)
    {
        EquipCheckTask task = taskMapper.selectTaskById(taskId);
        String plant = task == null ? "" : task.getPlant();
        return assetMapper.selectUncheckedByTask(taskId, plant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int finishTask(Long taskId, String operName)
    {
        List<EquipAsset> unchecked = selectUncheckedAssets(taskId);
        List<Long> ids = new ArrayList<>();
        for (EquipAsset asset : unchecked)
        {
            ids.add(asset.getAssetId());
        }
        if (!ids.isEmpty())
        {
            assetMapper.markMissing(ids, taskId);
        }

        EquipCheckTask task = new EquipCheckTask();
        task.setTaskId(taskId);
        task.setStatus("2");
        task.setScanCount(recordMapper.countScanByTask(taskId));
        task.setDiffCount(recordMapper.countDiffByTask(taskId) + ids.size());
        task.setUpdateBy(operName);
        taskMapper.updateTask(task);
        return ids.size();
    }
}
