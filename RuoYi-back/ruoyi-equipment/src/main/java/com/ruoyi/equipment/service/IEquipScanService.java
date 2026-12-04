package com.ruoyi.equipment.service;

import com.ruoyi.equipment.domain.vo.EquipScanVo;

/**
 * 扫码 服务层
 *
 * 面向手机端（小程序 / H5 / PDA）的两个动作：
 * 1) 扫资产码查位置
 * 2) 扫位置码 + 资产码做盘点登记
 *
 * @author ruoyi
 */
public interface IEquipScanService
{
    /** 扫资产码查询资产与其所在位置 */
    public EquipScanVo scanQuery(String code);

    /** 盘点提交：位置码 + 资产码 */
    public EquipScanVo scanSubmit(Long taskId, String locationCode, String assetCode,
                                  String operator, String terminal);

    /** 确认位置变更：把差异记录落到台账（管理员动作） */
    public int confirmLocation(Long assetId, Long locationId, String operator);
}
