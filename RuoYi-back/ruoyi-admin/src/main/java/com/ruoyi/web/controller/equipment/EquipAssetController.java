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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.equipment.domain.EquipAsset;
import com.ruoyi.equipment.service.IEquipAssetService;

/**
 * 资产台账 Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/asset")
public class EquipAssetController extends BaseController
{
    @Autowired
    private IEquipAssetService assetService;

    /**
     * 资产台账列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquipAsset equipAsset)
    {
        startPage();
        List<EquipAsset> list = assetService.selectEquipAssetList(equipAsset);
        return getDataTable(list);
    }

    /**
     * 台账总览统计（顶部数据卡与定位覆盖率使用）
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:list')")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        return success(assetService.getStats());
    }

    /**
     * 工厂 / 保管部门下拉选项
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:list')")
    @GetMapping("/options")
    public AjaxResult options()
    {
        return success(assetService.getOptions());
    }

    /**
     * 导出资产台账
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:export')")
    @Log(title = "资产台账", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquipAsset equipAsset)
    {
        List<EquipAsset> list = assetService.selectEquipAssetList(equipAsset);
        ExcelUtil<EquipAsset> util = new ExcelUtil<>(EquipAsset.class);
        util.exportExcel(response, list, "资产台账");
    }

    /**
     * 资产详情
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:query')")
    @GetMapping("/{assetId}")
    public AjaxResult getInfo(@PathVariable Long assetId)
    {
        return success(assetService.selectEquipAssetById(assetId));
    }

    /**
     * 修改资产（仅本地维护字段：位置、备注）
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:edit')")
    @Log(title = "资产台账", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquipAsset equipAsset)
    {
        equipAsset.setUpdateBy(getUsername());
        return toAjax(assetService.updateEquipAsset(equipAsset));
    }

    /**
     * 导入 SAP 固定资产导出文件（xlsx）
     *
     * 只刷新 sap_* 镜像列，本地已采集的精细位置与核对记录不会被覆盖。
     */
    @PreAuthorize("@ss.hasPermi('equipment:asset:import')")
    @Log(title = "资产台账", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(@RequestParam("file") MultipartFile file) throws Exception
    {
        ExcelUtil<EquipAsset> util = new ExcelUtil<>(EquipAsset.class);
        List<EquipAsset> list = util.importExcel(file.getInputStream());
        if (list == null || list.isEmpty())
        {
            return error("导入文件无有效数据，请确认表头与 SAP 导出模板一致");
        }
        int rows = assetService.syncFromSap(list, getUsername());
        return success("解析 " + list.size() + " 行，同步 " + rows + " 条");
    }
}
