package com.ruoyi.equipment.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.equipment.domain.EquipCheckTask;
import com.ruoyi.equipment.domain.EquipAsset;

/**
 * 设备盘点任务 Mapper 接口
 *
 * @author ruoyi
 */
public interface EquipCheckTaskMapper
{
    /** 条件查询任务列表 */
    public List<EquipCheckTask> selectTaskList(EquipCheckTask task);

    /** 按主键查询 */
    public EquipCheckTask selectTaskById(Long taskId);

    /** 按任务编号查询 */
    public EquipCheckTask selectTaskByNo(String taskNo);

    /** 新增任务 */
    public int insertTask(EquipCheckTask task);

    /** 修改任务 */
    public int updateTask(EquipCheckTask task);

    /** 删除任务（逻辑不删记录，仅删任务行） */
    public int deleteTaskByIds(Long[] taskIds);

    /** 按位置范围统计计划台数 */
    public int countPlanByLocationIds(@Param("locationIds") List<Long> locationIds);

    /** 按部门范围统计计划台数 */
    public int countPlanByDepts(@Param("depts") List<String> depts);

    /** 按工厂统计计划台数 */
    public int countPlanByPlant(@Param("plant") String plant);
}
