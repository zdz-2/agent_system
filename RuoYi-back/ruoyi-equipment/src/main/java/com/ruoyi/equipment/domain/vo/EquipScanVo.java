package com.ruoyi.equipment.domain.vo;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 扫码查询/提交 返回结果
 *
 * @author ruoyi
 */
@Data
public class EquipScanVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 是否在台账中找到 */
    private Boolean found = Boolean.FALSE;

    /** 提示信息 */
    private String message;

    /** 扫描到的原始内容 */
    private String code;

    /** 资产信息 */
    private Long assetId;
    private String assetNo;
    private String mainNo;
    private String subNo;
    private String assetDesc;
    private String modelSpec;
    private String assetClassName;
    private String keeperName;
    private String keeperDeptName;
    private String statusDesc;
    private String plant;

    /** SAP 登记的粗位置（楼栋/车间级） */
    private String sapLocationName;

    /** 本系统精细位置 */
    private Long locationId;
    private String locationCode;
    private String locationName;
    private String locationPath;

    /** 核对信息 */
    private String checkStatus;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastCheckTime;
    private String lastCheckBy;

    /** 当前任务内是否已扫过 */
    private Boolean scannedInTask = Boolean.FALSE;

    /** 本次提交结论 */
    private String scanType;
    private String checkResult;

    /** 任务进度 */
    private Integer taskScanCount;
    private Integer taskDiffCount;

}
