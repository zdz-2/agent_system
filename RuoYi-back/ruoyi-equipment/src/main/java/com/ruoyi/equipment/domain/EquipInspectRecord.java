package com.ruoyi.equipment.domain;

import java.io.Serial;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 点检执行记录 eq_inspect_record
 *
 * @author ruoyi
 */
@Data
public class EquipInspectRecord extends BaseEntity
{
    @Serial
    private static final long serialVersionUID = 1L;

    private Long recordId;

    /** 点检单号 */
    @Excel(name = "点检单号")
    private String recordNo;

    private Long assetId;

    /** 资产编号 */
    @Excel(name = "资产编号")
    private String assetNo;

    /** 设备名称快照 */
    @Excel(name = "设备名称")
    private String assetName;

    private Long locationId;

    private String locationCode;

    /** 点检时的位置全路径 */
    @Excel(name = "点检位置")
    private String locationPath;

    /** 点检人 */
    @Excel(name = "点检人")
    private String inspector;

    /** 点检时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "点检时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date checkTime;

    /** 点检结论（0正常 1异常） */
    @Excel(name = "点检结论", readConverterExp = "0=正常,1=异常")
    private String result;

    /** 点检项总数 */
    private Integer itemCount;

    /** 异常项数 */
    @Excel(name = "异常项数")
    private Integer abnormalCount;

    /** 明细快照 JSON */
    private String detailJson;

    /** 现场照片，逗号分隔 */
    private String photoUrls;

    /** 自动派生的维修工单ID */
    private Long orderId;

    /** 终端标识 */
    private String terminal;

    /** 工单号（联表输出） */
    private String orderNo;

    /** 工单状态（联表输出） */
    private String orderStatus;
}
