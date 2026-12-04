package com.ruoyi.web.controller.equipment;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.equipment.domain.EquipCheckRecord;
import com.ruoyi.equipment.domain.EquipCheckTask;
import com.ruoyi.equipment.service.IEquipCheckTaskService;

/**
 * 盘点任务 Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/task")
public class EquipCheckTaskController extends BaseController
{
    @Autowired
    private IEquipCheckTaskService taskService;

    /**
     * 任务列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquipCheckTask task)
    {
        startPage();
        List<EquipCheckTask> list = taskService.selectTaskList(task);
        return getDataTable(list);
    }

    /**
     * 任务详情
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:query')")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable Long taskId)
    {
        return success(taskService.selectTaskById(taskId));
    }

    /**
     * 任务进度（计划 / 已扫 / 差异 / 完成率 / 未扫数）
     */
    @GetMapping("/progress/{taskId}")
    public AjaxResult progress(@PathVariable Long taskId)
    {
        return success(taskService.selectTaskProgress(taskId));
    }

    /**
     * 盘点记录列表
     */
    @GetMapping("/record/list")
    public TableDataInfo recordList(EquipCheckRecord record)
    {
        startPage();
        List<EquipCheckRecord> list = taskService.selectRecordList(record);
        return getDataTable(list);
    }

    /**
     * 盘亏清单（任务范围内未扫到的资产）
     */
    @GetMapping("/unchecked/{taskId}")
    public TableDataInfo unchecked(@PathVariable Long taskId)
    {
        startPage();
        List<?> list = taskService.selectUncheckedAssets(taskId);
        return getDataTable(list);
    }

    /**
     * 导出盘点结果
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:export')")
    @Log(title = "盘点任务", businessType = BusinessType.EXPORT)
    @PostMapping("/record/export")
    public void exportRecord(HttpServletResponse response, EquipCheckRecord record)
    {
        List<EquipCheckRecord> list = taskService.selectRecordList(record);
        ExcelUtil<EquipCheckRecord> util = new ExcelUtil<>(EquipCheckRecord.class);
        util.exportExcel(response, list, "盘点记录");
    }

    /**
     * 新增盘点任务
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:add')")
    @Log(title = "盘点任务", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EquipCheckTask task)
    {
        task.setCreateBy(getUsername());
        return toAjax(taskService.insertTask(task));
    }

    /**
     * 修改盘点任务
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:edit')")
    @Log(title = "盘点任务", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquipCheckTask task)
    {
        task.setUpdateBy(getUsername());
        return toAjax(taskService.updateTask(task));
    }

    /**
     * 结束任务：把未扫资产标记为盘亏并归档
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:edit')")
    @Log(title = "盘点任务", businessType = BusinessType.UPDATE)
    @PostMapping("/finish/{taskId}")
    public AjaxResult finish(@PathVariable Long taskId)
    {
        int missing = taskService.finishTask(taskId, getUsername());
        return success("任务已结束，标记盘亏 " + missing + " 台");
    }

    /**
     * 删除盘点任务
     */
    @PreAuthorize("@ss.hasPermi('equipment:task:remove')")
    @Log(title = "盘点任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(taskService.deleteTaskByIds(taskIds, getUsername()));
    }
}
