package com.ruoyi.equipment.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.equipment.domain.EquipAsset;
import com.ruoyi.equipment.domain.EquipCheckRecord;
import com.ruoyi.equipment.domain.EquipCheckTask;

/**
 * 设备盘点任务 服务层
 *
 * @author ruoyi
 */
public interface IEquipCheckTaskService
{
    /** 条件查询任务列表 */
    public List<EquipCheckTask> selectTaskList(EquipCheckTask task);

    /** 按主键查询 */
    public EquipCheckTask selectTaskById(Long taskId);

    /** 新增任务（自动生成任务编号并按范围统计计划台数） */
    public int insertTask(EquipCheckTask task);

    /** 修改任务 */
    public int updateTask(EquipCheckTask task);

    /** 批量删除任务 */
    public int deleteTaskByIds(Long[] taskIds, String operName);

    /** 查询任务内的盘点记录 */
    public List<EquipCheckRecord> selectRecordList(EquipCheckRecord record);

    /** 任务进度：计划/已扫/差异/完成率 */
    public Map<String, Object> selectTaskProgress(Long taskId);

    /** 盘亏清单（任务范围内未被扫到的资产） */
    public List<EquipAsset> selectUncheckedAssets(Long taskId);

    /** 结束任务：重算进度并把盘亏资产打标 */
    public int finishTask(Long taskId, String operName);
}
