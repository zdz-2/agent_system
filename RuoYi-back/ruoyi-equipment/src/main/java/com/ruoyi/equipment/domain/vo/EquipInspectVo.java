package com.ruoyi.equipment.domain.vo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.equipment.domain.EquipInspectItem;
import lombok.Data;

/**
 * 手机扫码端 · 设备点检视图
 *
 * @author ruoyi
 */
@Data
public class EquipInspectVo implements Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;

    /** 扫码内容 */
    private String code;

    /** 是否命中台账 */
    private Boolean found = Boolean.FALSE;

    /** 提示信息 */
    private String message;

    private Long assetId;

    private String assetNo;

    /** 设备名称（中文，兼容 asset_desc） */
    private String assetDesc;

    private String nameEn;

    private String nameVi;

    private String modelSpec;

    private String assetClassName;

    private String plant;

    private String keeperName;

    private String keeperDeptName;

    private String statusDesc;

    /** 设备运行状态 0正常 1待修 2停用 */
    private String devStatus;

    /** 是否纳入点检 */
    private String inspectFlag;

    private Long locationId;

    private String locationCode;

    private String locationPath;

    /** 最近点检时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastInspectTime;

    /** 最近点检结果 */
    private String lastInspectResult;

    /** 未关闭工单号 */
    private String openOrderNo;

    /** 未关闭工单状态 */
    private String openOrderStatus;

    /** 本次点检项 */
    private List<EquipInspectItem> items = new ArrayList<>();

    /** 本次点检单号 */
    private String recordNo;

    /** 本次生成的工单号 */
    private String orderNo;
}
