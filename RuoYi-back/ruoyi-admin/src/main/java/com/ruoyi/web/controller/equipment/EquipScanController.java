package com.ruoyi.web.controller.equipment;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.equipment.service.IEquipScanService;

/**
 * 扫码接口 Controller（手机端 / 小程序 / PDA 调用）
 *
 * 说明：这些接口只要求登录态，不额外校验菜单权限，
 * 便于盘点员用小程序账号直接扫码作业。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/scan")
public class EquipScanController extends BaseController
{
    @Autowired
    private IEquipScanService scanService;

    /**
     * 扫资产码查询所在位置
     *
     * GET /equipment/scan/query?code=001602000000
     */
    @GetMapping("/query")
    public AjaxResult query(@RequestParam("code") String code)
    {
        return success(scanService.scanQuery(code));
    }

    /**
     * 盘点提交：先扫位置码，再扫资产码
     *
     * POST /equipment/scan/submit
     * { "taskId": 1, "locationCode": "VN-QC1-A-A1F-L03-W08", "assetCode": "002604005573",
     *   "terminal": "HUAWEI-P40" }
     */
    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody Map<String, Object> body)
    {
        Long taskId = toLong(body.get("taskId"));
        String locationCode = toStr(body.get("locationCode"));
        String assetCode = toStr(body.get("assetCode"));
        String terminal = toStr(body.get("terminal"));
        if (taskId == null)
        {
            return error("taskId 不能为空");
        }
        if (StringUtils.isEmpty(locationCode))
        {
            return error("locationCode 不能为空，请先扫描位置码");
        }
        return success(scanService.scanSubmit(taskId, locationCode, assetCode, getUsername(), terminal));
    }

    /**
     * 确认位置变更（把盘点中发现的差异落到台账）
     *
     * POST /equipment/scan/confirm  { "assetId": 10001, "locationId": 1001 }
     */
    @PostMapping("/confirm")
    public AjaxResult confirm(@RequestBody Map<String, Object> body)
    {
        Long assetId = toLong(body.get("assetId"));
        Long locationId = toLong(body.get("locationId"));
        if (assetId == null || locationId == null)
        {
            return error("assetId 与 locationId 不能为空");
        }
        return toAjax(scanService.confirmLocation(assetId, locationId, getUsername()));
    }

    private Long toLong(Object value)
    {
        if (value == null || StringUtils.isEmpty(String.valueOf(value)))
        {
            return null;
        }
        try
        {
            return Long.valueOf(String.valueOf(value).trim());
        }
        catch (NumberFormatException e)
        {
            throw new ServiceException("参数格式错误：" + value);
        }
    }

    private String toStr(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
