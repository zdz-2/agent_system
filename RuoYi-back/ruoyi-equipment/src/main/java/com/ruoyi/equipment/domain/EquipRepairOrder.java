package com.ruoyi.equipment.domain;

import java.io.Serial;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 维修工单 eq_repair_order
 *
 * @author ruoyi
 */
@Data
public class EquipRepairOrder extends BaseEntity
{
    @Serial
    private static final long serialVersionUID = 1L;

    private Long orderId;

    /** 维修工单号 */
    @Excel(name = "工单号")
    private String orderNo;

    private Long assetId;

    /** 故障设备编号 */
    @Excel(name = "设备编号")
    private String assetNo;

    /** 设备名称快照 */
    @Excel(name = "设备名称")
    private String assetName;

    private Long locationId;

    /** 位置全路径 */
    @Excel(name = "位置")
    private String locationPath;

    /** 关联异常点检记录 */
    private Long recordId;

    /** 故障描述 */
    @Excel(name = "故障描述")
    private String faultDesc;

    /** 故障现场照片 */
    private String beforePhotos;

    /** 报修人 */
    @Excel(name = "报修人")
    private String reporter;

    /** 报修时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "报修时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date reportTime;

    /** 维修人 */
    @Excel(name = "维修人")
    private String repairer;

    /** 接单时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date acceptTime;

    /** 故障原因与维修对策 */
    @Excel(name = "维修对策")
    private String solution;

    /** 维修完工照片 */
    private String afterPhotos;

    /** 工单状态（0待接单 1维修中 2已完工） */
    @Excel(name = "工单状态", readConverterExp = "0=待接单,1=维修中,2=已完工")
    private String status;

    /** 完工时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "完工时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;

    /** 是否超时（待接单超过 24 小时，非表字段） */
    private String overdue;
}
