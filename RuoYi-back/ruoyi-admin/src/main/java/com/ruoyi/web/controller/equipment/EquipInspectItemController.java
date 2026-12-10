package com.ruoyi.web.controller.equipment;

import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.equipment.domain.EquipInspectItem;
import com.ruoyi.equipment.service.IEquipInspectService;

/**
 * 点检标准 Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/inspectItem")
public class EquipInspectItemController extends BaseController
{
    @Autowired
    private IEquipInspectService inspectService;

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquipInspectItem item)
    {
        startPage();
        List<EquipInspectItem> list = inspectService.selectItemList(item);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:query')")
    @GetMapping("/{itemId}")
    public AjaxResult getInfo(@PathVariable Long itemId)
    {
        return success(inspectService.selectItemById(itemId));
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:add')")
    @Log(title = "点检标准", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EquipInspectItem item)
    {
        item.setCreateBy(getUsername());
        return toAjax(inspectService.insertItem(item));
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:edit')")
    @Log(title = "点检标准", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquipInspectItem item)
    {
        item.setUpdateBy(getUsername());
        return toAjax(inspectService.updateItem(item));
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:remove')")
    @Log(title = "点检标准", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds)
    {
        return toAjax(inspectService.deleteItem(itemIds));
    }

    /** 下载空白导入模板（仅表头，列名与 @Excel 注解一致） */
    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:list')")
    @PostMapping("/template")
    public void template(HttpServletResponse response)
    {
        ExcelUtil<EquipInspectItem> util = new ExcelUtil<>(EquipInspectItem.class);
        util.exportExcel(response, new java.util.ArrayList<>(), "点检标准导入模板");
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:add')")
    @Log(title = "点检标准", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(@RequestParam("file") MultipartFile file) throws Exception
    {
        ExcelUtil<EquipInspectItem> util = new ExcelUtil<>(EquipInspectItem.class);
        List<EquipInspectItem> list = util.importExcel(file.getInputStream());
        if (list == null || list.isEmpty())
        {
            return error("导入文件无有效数据，请先下载模板填写后再上传");
        }
        int rows = inspectService.importItems(list, getUsername());
        return success("解析 " + list.size() + " 行，导入 " + rows + " 条点检项");
    }

    @PreAuthorize("@ss.hasPermi('equipment:inspectItem:list')")
    @Log(title = "点检标准", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquipInspectItem item)
    {
        List<EquipInspectItem> list = inspectService.selectItemList(item);
        ExcelUtil<EquipInspectItem> util = new ExcelUtil<>(EquipInspectItem.class);
        util.exportExcel(response, list, "点检标准");
    }
}
