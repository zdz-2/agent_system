package com.ruoyi.web.controller.equipment;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.equipment.domain.EquipRepairOrder;
import com.ruoyi.equipment.domain.vo.EquipInspectSubmitVo;
import com.ruoyi.equipment.service.IEquipInspectService;
import com.ruoyi.equipment.service.IEquipRepairService;

/**
 * 手机扫码端 Controller
 *
 * 仅供 /m/device 等移动端页面调用：只校验登录态，不绑定菜单权限，
 * 这样一线操作工与维修工不必被授予 PC 端菜单即可作业。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/equipment/app")
public class EquipAppController extends BaseController
{
    @Autowired
    private IEquipInspectService inspectService;

    @Autowired
    private IEquipRepairService repairService;

    /**
     * 扫码取设备与点检项
     */
    @GetMapping("/device")
    public AjaxResult device(@RequestParam("code") String code)
    {
        return success(inspectService.getDeviceView(code));
    }

    /**
     * 提交点检
     */
    @Log(title = "手机点检", businessType = BusinessType.INSERT)
    @PostMapping("/check")
    public AjaxResult check(@RequestBody EquipInspectSubmitVo vo, HttpServletRequest request)
    {
        String ua = request.getHeader("User-Agent");
        String terminal = ua == null ? "" : (ua.length() > 64 ? ua.substring(0, 64) : ua);
        return success(inspectService.submitInspect(vo, getUsername(), terminal));
    }

    /**
     * 维修工单列表（默认只取未关闭工单）
     */
    @GetMapping("/orders")
    public AjaxResult orders(EquipRepairOrder order)
    {
        List<EquipRepairOrder> list = repairService.selectOrderList(order);
        if (list.size() > 100)
        {
            list = list.subList(0, 100);
        }
        return success(list);
    }

    @GetMapping("/order/{orderId}")
    public AjaxResult orderInfo(@PathVariable Long orderId)
    {
        return success(repairService.selectOrderById(orderId));
    }

    @PostMapping("/order/{orderId}/accept")
    public AjaxResult accept(@PathVariable Long orderId)
    {
        return toAjax(repairService.acceptOrder(orderId, getUsername()));
    }

    @PostMapping("/order/{orderId}/finish")
    public AjaxResult finish(@PathVariable Long orderId, @RequestBody EquipRepairOrder body)
    {
        return toAjax(repairService.finishOrder(orderId, body.getSolution(), body.getAfterPhotos(), getUsername()));
    }
}
