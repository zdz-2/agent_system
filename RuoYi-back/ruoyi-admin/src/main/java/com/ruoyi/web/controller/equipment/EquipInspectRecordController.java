package com.ruoyi.web.controller.equipment;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.equipment.domain.EquipInspectRecord;
import com.ruoyi.equipment.service.IEquipInspectService;

/**
 * 点检记录 Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/inspectRecord")
public class EquipInspectRecordController extends BaseController
{
    @Autowired
    private IEquipInspectService inspectService;

    @PreAuthorize("@ss.hasPermi('equipment:inspectRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquipInspectRecord record)
    {
        startPage();
        List<EquipInspectRecord> list = inspectService.selectRecordList(record);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectRecord:list')")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        return success(inspectService.getStats());
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectRecord:query')")
    @GetMapping("/{recordId}")
    public AjaxResult getInfo(@PathVariable Long recordId)
    {
        return success(inspectService.selectRecordById(recordId));
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectRecord:export')")
    @Log(title = "点检记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquipInspectRecord record)
    {
        List<EquipInspectRecord> list = inspectService.selectRecordList(record);
        ExcelUtil<EquipInspectRecord> util = new ExcelUtil<>(EquipInspectRecord.class);
        util.exportExcel(response, list, "点检记录");
    }
}
