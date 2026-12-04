package com.ruoyi.web.controller.equipment;

import java.util.List;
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
import com.ruoyi.equipment.domain.EquipLocation;
import com.ruoyi.equipment.service.IEquipLocationService;

/**
 * 位置库 Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/location")
public class EquipLocationController extends BaseController
{
    @Autowired
    private IEquipLocationService locationService;

    /**
     * 位置列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:location:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquipLocation location)
    {
        startPage();
        List<EquipLocation> list = locationService.selectLocationList(location);
        return getDataTable(list);
    }

    /**
     * 位置树（供下拉与级联选择使用）
     */
    @GetMapping("/treeselect")
    public AjaxResult treeselect(EquipLocation location)
    {
        return success(locationService.selectLocationTree(location));
    }

    /**
     * 位置详情
     */
    @PreAuthorize("@ss.hasPermi('equipment:location:query')")
    @GetMapping("/{locationId}")
    public AjaxResult getInfo(@PathVariable Long locationId)
    {
        return success(locationService.selectLocationById(locationId));
    }

    /**
     * 按位置码查询（扫位置码时校验是否正确）
     */
    @GetMapping("/code/{locationCode}")
    public AjaxResult getByCode(@PathVariable String locationCode)
    {
        EquipLocation location = locationService.selectLocationByCode(locationCode);
        if (location == null)
        {
            return error("位置码未登记：" + locationCode);
        }
        return success(location);
    }

    /**
     * 新增位置
     */
    @PreAuthorize("@ss.hasPermi('equipment:location:add')")
    @Log(title = "位置管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EquipLocation location)
    {
        if (!locationService.checkLocationCodeUnique(location))
        {
            return error("新增位置'" + location.getLocationName() + "'失败，位置码已存在");
        }
        location.setCreateBy(getUsername());
        return toAjax(locationService.insertLocation(location));
    }

    /**
     * 修改位置
     */
    @PreAuthorize("@ss.hasPermi('equipment:location:edit')")
    @Log(title = "位置管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquipLocation location)
    {
        if (!locationService.checkLocationCodeUnique(location))
        {
            return error("修改位置'" + location.getLocationName() + "'失败，位置码已存在");
        }
        location.setUpdateBy(getUsername());
        return toAjax(locationService.updateLocation(location));
    }

    /**
     * 删除位置
     */
    @PreAuthorize("@ss.hasPermi('equipment:location:remove')")
    @Log(title = "位置管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{locationIds}")
    public AjaxResult remove(@PathVariable Long[] locationIds)
    {
        return toAjax(locationService.deleteLocationByIds(locationIds, getUsername()));
    }
}
