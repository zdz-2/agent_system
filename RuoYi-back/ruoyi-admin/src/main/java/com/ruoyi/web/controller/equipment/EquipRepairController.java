package com.ruoyi.web.controller.equipment;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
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
import com.ruoyi.equipment.domain.EquipRepairOrder;
import com.ruoyi.equipment.service.IEquipRepairService;

/**
 * 维修工单 Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/repair")
public class EquipRepairController extends BaseController
{
    @Autowired
    private IEquipRepairService repairService;

    @PreAuthorize("@ss.hasPermi('equipment:repair:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquipRepairOrder order)
    {
        startPage();
        List<EquipRepairOrder> list = repairService.selectOrderList(order);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('equipment:repair:list')")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        return success(repairService.getStats());
    }

    @PreAuthorize("@ss.hasPermi('equipment:repair:query')")
    @GetMapping("/{orderId}")
    public AjaxResult getInfo(@PathVariable Long orderId)
    {
        return success(repairService.selectOrderById(orderId));
    }

    /**
     * 接单（维修工）
     */
    @PreAuthorize("@ss.hasPermi('equipment:repair:accept')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/{orderId}/accept")
    public AjaxResult accept(@PathVariable Long orderId)
    {
        return toAjax(repairService.acceptOrder(orderId, getUsername()));
    }

    /**
     * 完工提交（原因 + 维修后照片）
     */
    @PreAuthorize("@ss.hasPermi('equipment:repair:finish')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/{orderId}/finish")
    public AjaxResult finish(@PathVariable Long orderId, @RequestBody EquipRepairOrder body)
    {
        return toAjax(repairService.finishOrder(orderId, body.getSolution(), body.getAfterPhotos(), getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('equipment:repair:export')")
    @Log(title = "维修工单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquipRepairOrder order)
    {
        List<EquipRepairOrder> list = repairService.selectOrderList(order);
        ExcelUtil<EquipRepairOrder> util = new ExcelUtil<>(EquipRepairOrder.class);
        util.exportExcel(response, list, "维修工单");
    }
}
