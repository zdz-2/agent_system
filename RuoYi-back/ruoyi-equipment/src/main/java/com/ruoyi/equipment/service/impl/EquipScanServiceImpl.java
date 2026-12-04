package com.ruoyi.equipment.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.domain.EquipAsset;
import com.ruoyi.equipment.domain.EquipCheckRecord;
import com.ruoyi.equipment.domain.EquipCheckTask;
import com.ruoyi.equipment.domain.EquipLocation;
import com.ruoyi.equipment.domain.vo.EquipScanVo;
import com.ruoyi.equipment.mapper.EquipAssetMapper;
import com.ruoyi.equipment.mapper.EquipCheckRecordMapper;
import com.ruoyi.equipment.mapper.EquipCheckTaskMapper;
import com.ruoyi.equipment.mapper.EquipLocationMapper;
import com.ruoyi.equipment.service.IEquipScanService;

/**
 * 扫码 服务层实现
 *
 * @author ruoyi
 */
@Service
public class EquipScanServiceImpl implements IEquipScanService
{
    @Autowired
    private EquipAssetMapper assetMapper;

    @Autowired
    private EquipLocationMapper locationMapper;

    @Autowired
    private EquipCheckTaskMapper taskMapper;

    @Autowired
    private EquipCheckRecordMapper recordMapper;

    @Override
    public EquipScanVo scanQuery(String code)
    {
        EquipScanVo vo = new EquipScanVo();
        vo.setCode(code);
        if (StringUtils.isEmpty(code))
        {
            vo.setMessage("扫码内容为空");
            return vo;
        }
        EquipAsset asset = assetMapper.selectEquipAssetByCode(code.trim());
        if (asset == null)
        {
            vo.setMessage("台账中未找到该资产编号，请确认标签或先导入台账");
            return vo;
        }
        fillAsset(vo, asset);
        vo.setFound(Boolean.TRUE);
        vo.setMessage("查询成功");
        return vo;
    }

    /**
     * 把资产信息灌入返回对象，并补齐精细位置与路径
     */
    private void fillAsset(EquipScanVo vo, EquipAsset asset)
    {
        vo.setAssetId(asset.getAssetId());
        vo.setAssetNo(asset.getAssetNo());
        vo.setMainNo(asset.getMainNo());
        vo.setSubNo(asset.getSubNo());
        vo.setAssetDesc(asset.getAssetDesc());
        vo.setModelSpec(asset.getModelSpec());
        vo.setAssetClassName(asset.getAssetClassName());
        vo.setKeeperName(asset.getKeeperName());
        vo.setKeeperDeptName(asset.getKeeperDeptName());
        vo.setStatusDesc(asset.getStatusDesc());
        vo.setPlant(asset.getPlant());
        vo.setSapLocationName(asset.getSapLocationName());
        vo.setLocationId(asset.getLocationId());
        vo.setLocationCode(asset.getLocationCode());
        vo.setLocationName(asset.getLocationName());
        vo.setCheckStatus(asset.getCheckStatus());
        vo.setLastCheckTime(asset.getLastCheckTime());
        vo.setLastCheckBy(asset.getLastCheckBy());

        EquipLocation loc = null;
        if (asset.getLocationId() != null)
        {
            loc = locationMapper.selectLocationById(asset.getLocationId());
        }
        if (loc != null)
        {
            vo.setLocationPath(buildPath(loc));
        }
        else if (StringUtils.isNotEmpty(asset.getSapLocationName()))
        {
            // 只有 SAP 粗位置时的提示
            vo.setLocationPath("（仅 SAP 登记位置：" + asset.getSapLocationName() + "）");
        }
    }

    /**
     * 拼接位置全路径：厂区 / 楼栋 / 楼层 / 工位
     */
    private String buildPath(EquipLocation loc)
    {
        List<String> names = new ArrayList<>();
        String ancestors = loc.getAncestors();
        if (StringUtils.isNotEmpty(ancestors))
        {
            for (String idStr : ancestors.split(","))
            {
                String s = idStr.trim();
                if (!s.isEmpty() && !"0".equals(s))
                {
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
                        // 忽略异常祖级项
                    }
                }
            }
        }
        names.add(loc.getLocationName());
        return String.join(" / ", names);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EquipScanVo scanSubmit(Long taskId, String locationCode, String assetCode,
                                  String operator, String terminal)
    {
        EquipCheckTask task = taskMapper.selectTaskById(taskId);
        if (task == null)
        {
            throw new ServiceException("盘点任务不存在");
        }
        if ("2".equals(task.getStatus()) || "3".equals(task.getStatus()))
        {
            throw new ServiceException("任务已结束，不能继续扫码");
        }
        EquipLocation location = locationMapper.selectLocationByCode(locationCode);
        if (location == null)
        {
            throw new ServiceException("位置码未登记：" + locationCode);
        }
        if (StringUtils.isEmpty(assetCode))
        {
            throw new ServiceException("资产码为空");
        }

        String code = assetCode.trim();
        EquipAsset asset = assetMapper.selectEquipAssetByCode(code);
        EquipScanVo vo = new EquipScanVo();
        vo.setCode(code);

        // 未登记资产：记为盘盈
        if (asset == null)
        {
            if (recordMapper.selectRecordByTaskAsset(taskId, code) != null)
            {
                throw new ServiceException("该编号本任务已扫描，请勿重复扫描");
            }
            EquipCheckRecord record = newRecord(taskId, null, code, location, null, "4", "4", operator, terminal);
            record.setRemark("台账中无此资产，标记盘盈");
            recordMapper.insertRecord(record);
            refreshTaskCount(taskId);
            vo.setFound(Boolean.FALSE);
            vo.setScanType("4");
            vo.setCheckResult("4");
            vo.setMessage("台账中无此编号，已记为盘盈，请人工核实");
            vo.setTaskScanCount(recordMapper.countScanByTask(taskId));
            vo.setTaskDiffCount(recordMapper.countDiffByTask(taskId));
            return vo;
        }

        fillAsset(vo, asset);
        vo.setFound(Boolean.TRUE);

        // 幂等：同一任务同一资产只记一条
        EquipCheckRecord exists = recordMapper.selectRecordByTaskAsset(taskId, asset.getAssetNo());
        if (exists != null)
        {
            throw new ServiceException("该资产本任务已扫描（" + asset.getAssetNo() + "），请勿重复扫描");
        }

        Long lastLocationId = asset.getLocationId();
        boolean sameLocation = Objects.equals(lastLocationId, location.getLocationId());
        boolean firstScan = lastLocationId == null;

        String scanType = firstScan ? "1" : (sameLocation ? "1" : "3");
        String checkResult = (firstScan || sameLocation) ? "1" : "2";
        String message = "核对正常";

        // 待报废资产单独标注，避免被当作正常
        if (StringUtils.isNotEmpty(asset.getStatusDesc()) && asset.getStatusDesc().contains("待报废"))
        {
            checkResult = "3";
            message = "该资产 SAP 状态为待报废，请确认实物处置情况";
        }
        else if ("2".equals(checkResult))
        {
            message = "位置与台账不一致（本次扫描位置：" + location.getLocationName()
                    + "），已记为差异，台账位置未自动修改";
        }

        EquipCheckRecord record = newRecord(taskId, asset.getAssetId(), asset.getAssetNo(),
                location, lastLocationId, scanType, checkResult, operator, terminal);
        recordMapper.insertRecord(record);

        // 回写资产：位置不符时不自动覆盖 location_id，只标记核对状态
        EquipAsset update = new EquipAsset();
        update.setAssetId(asset.getAssetId());
        update.setLastCheckBy(operator);
        update.setLastCheckTask(taskId);
        if ("2".equals(checkResult))
        {
            update.setCheckStatus("3");
            update.setLocationId(null);
        }
        else if ("3".equals(checkResult))
        {
            // 待报废资产同样不改写位置，仅记录核对动作
            update.setCheckStatus("1");
        }
        else
        {
            update.setCheckStatus("1");
            update.setLocationId(location.getLocationId());
            // 首次扫码即完成定位，回填响应里的位置，避免手机端仍显示“未登记位置”
            vo.setLocationId(location.getLocationId());
            vo.setLocationCode(location.getLocationCode());
            vo.setLocationName(location.getLocationName());
            vo.setLocationPath(buildPath(location));
        }
        assetMapper.updateCheckResult(update);
        vo.setCheckStatus(update.getCheckStatus());

        // 任务首次扫码自动置为“进行中”，避免任务列表长期停留在“待开始”
        if ("0".equals(task.getStatus()))
        {
            EquipCheckTask start = new EquipCheckTask();
            start.setTaskId(taskId);
            start.setStatus("1");
            taskMapper.updateTask(start);
        }

        refreshTaskCount(taskId);

        vo.setScanType(scanType);
        vo.setCheckResult(checkResult);
        vo.setMessage(message);
        vo.setScannedInTask(Boolean.TRUE);
        vo.setTaskScanCount(recordMapper.countScanByTask(taskId));
        vo.setTaskDiffCount(recordMapper.countDiffByTask(taskId));
        return vo;
    }

    private EquipCheckRecord newRecord(Long taskId, Long assetId, String assetNo, EquipLocation location,
                                       Long lastLocationId, String scanType, String checkResult,
                                       String operator, String terminal)
    {
        EquipCheckRecord record = new EquipCheckRecord();
        record.setTaskId(taskId);
        record.setAssetId(assetId);
        record.setAssetNo(assetNo);
        record.setScanLocationId(location.getLocationId());
        record.setScanLocationCode(location.getLocationCode());
        record.setLastLocationId(lastLocationId);
        record.setScanType(scanType);
        record.setCheckResult(checkResult);
        record.setOperator(operator);
        record.setTerminal(terminal);
        return record;
    }

    /**
     * 刷新任务的已扫/差异计数
     */
    private void refreshTaskCount(Long taskId)
    {
        EquipCheckTask task = new EquipCheckTask();
        task.setTaskId(taskId);
        task.setScanCount(recordMapper.countScanByTask(taskId));
        task.setDiffCount(recordMapper.countDiffByTask(taskId));
        taskMapper.updateTask(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int confirmLocation(Long assetId, Long locationId, String operator)
    {
        EquipAsset asset = assetMapper.selectEquipAssetById(assetId);
        if (asset == null)
        {
            throw new ServiceException("资产不存在");
        }
        EquipLocation location = locationMapper.selectLocationById(locationId);
        if (location == null)
        {
            throw new ServiceException("位置不存在");
        }
        EquipAsset update = new EquipAsset();
        update.setAssetId(assetId);
        update.setLocationId(locationId);
        update.setCheckStatus("1");
        update.setLastCheckBy(operator);
        update.setLastCheckTask(asset.getLastCheckTask());
        return assetMapper.updateCheckResult(update);
    }
}
