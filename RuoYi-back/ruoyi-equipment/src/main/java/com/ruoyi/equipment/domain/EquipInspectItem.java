package com.ruoyi.equipment.domain;

import java.io.Serial;
import java.math.BigDecimal;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 点检标准项 eq_inspect_item
 *
 * 适用范围分三级，解析时按「单台设备 > 资产分类 > 通用」优先：
 *   1 单台设备（scope_value = asset_no）
 *   2 按资产分类（scope_value = asset_class）
 *   3 通用（全部纳入点检的设备）
 *
 * @author ruoyi
 */
@Data
public class EquipInspectItem extends BaseEntity
{
    @Serial
    private static final long serialVersionUID = 1L;

    private Long itemId;

    /** 适用范围（1单台设备 2按资产分类 3通用） */
    @Excel(name = "适用范围类型(1单台/2分类/3通用)")
    private String scopeType;

    /** 范围取值（asset_no / asset_class） */
    @Excel(name = "范围取值")
    private String scopeValue;

    /** 范围显示名 */
    @Excel(name = "范围名称")
    private String scopeLabel;

    /** 点检项目（中文） */
    @Excel(name = "点检项目(中文)")
    private String itemZh;

    /** 点检项目（英文） */
    @Excel(name = "点检项目(英文)")
    private String itemEn;

    /** 点检项目（越南语） */
    @Excel(name = "点检项目(越南语)")
    private String itemVi;

    /** 录入类型（0状态勾选 1数值录入） */
    @Excel(name = "录入类型(0勾选/1数值)")
    private String inputType;

    /** 单位 */
    @Excel(name = "单位")
    private String unit;

    /** 正常最小值 */
    @Excel(name = "正常最小值")
    private BigDecimal minVal;

    /** 正常最大值 */
    @Excel(name = "正常最大值")
    private BigDecimal maxVal;

    /** 显示顺序 */
    @Excel(name = "显示顺序")
    private Integer sortOrder;

    /** 状态（0启用 1停用） */
    @Excel(name = "状态(0启用/1停用)")
    private String status;

    private String delFlag;
}
