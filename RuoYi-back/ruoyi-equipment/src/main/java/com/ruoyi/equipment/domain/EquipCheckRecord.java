package com.ruoyi.equipment.domain;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 设备盘点记录对象 equip_check_record
 *
 * @author ruoyi
 */
@Data
public class EquipCheckRecord implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long recordId;

    /** 任务ID */
    private Long taskId;

    /** 资产ID（盘盈时为空） */
    private Long assetId;

    /** 扫描到的资产编号 */
    private String assetNo;

    /** 资产描述（联表输出） */
    private String assetDesc;

    /** 扫描的位置ID */
    private Long scanLocationId;

    /** 扫描的位置码 */
    private String scanLocationCode;

    /** 扫描的位置名称（联表输出） */
    private String scanLocationName;

    /** 扫码前的旧位置ID */
    private Long lastLocationId;

    /** 旧位置名称（联表输出） */
    private String lastLocationName;

    /** 扫描类型（1首次 2重复 3位置变更 4盘盈） */
    private String scanType;

    /** 核对结果（1正常 2位置不符 3待报废 4盘盈） */
    private String checkResult;

    /** 操作人 */
    private String operator;

    /** 扫描时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date scanTime;

    /** 终端标识 */
    private String terminal;

    /** 备注 */
    private String remark;
}
