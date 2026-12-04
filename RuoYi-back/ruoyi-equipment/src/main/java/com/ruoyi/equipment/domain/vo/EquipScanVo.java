package com.ruoyi.equipment.domain.vo;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 扫码查询/提交 返回结果
 *
 * @author ruoyi
 */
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

    public Boolean getFound() { return found; }
    public void setFound(Boolean found) { this.found = found; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public String getAssetNo() { return assetNo; }
    public void setAssetNo(String assetNo) { this.assetNo = assetNo; }

    public String getMainNo() { return mainNo; }
    public void setMainNo(String mainNo) { this.mainNo = mainNo; }

    public String getSubNo() { return subNo; }
    public void setSubNo(String subNo) { this.subNo = subNo; }

    public String getAssetDesc() { return assetDesc; }
    public void setAssetDesc(String assetDesc) { this.assetDesc = assetDesc; }

    public String getModelSpec() { return modelSpec; }
    public void setModelSpec(String modelSpec) { this.modelSpec = modelSpec; }

    public String getAssetClassName() { return assetClassName; }
    public void setAssetClassName(String assetClassName) { this.assetClassName = assetClassName; }

    public String getKeeperName() { return keeperName; }
    public void setKeeperName(String keeperName) { this.keeperName = keeperName; }

    public String getKeeperDeptName() { return keeperDeptName; }
    public void setKeeperDeptName(String keeperDeptName) { this.keeperDeptName = keeperDeptName; }

    public String getStatusDesc() { return statusDesc; }
    public void setStatusDesc(String statusDesc) { this.statusDesc = statusDesc; }

    public String getPlant() { return plant; }
    public void setPlant(String plant) { this.plant = plant; }

    public String getSapLocationName() { return sapLocationName; }
    public void setSapLocationName(String sapLocationName) { this.sapLocationName = sapLocationName; }

    public Long getLocationId() { return locationId; }
    public void setLocationId(Long locationId) { this.locationId = locationId; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getLocationPath() { return locationPath; }
    public void setLocationPath(String locationPath) { this.locationPath = locationPath; }

    public String getCheckStatus() { return checkStatus; }
    public void setCheckStatus(String checkStatus) { this.checkStatus = checkStatus; }

    public Date getLastCheckTime() { return lastCheckTime; }
    public void setLastCheckTime(Date lastCheckTime) { this.lastCheckTime = lastCheckTime; }

    public String getLastCheckBy() { return lastCheckBy; }
    public void setLastCheckBy(String lastCheckBy) { this.lastCheckBy = lastCheckBy; }

    public Boolean getScannedInTask() { return scannedInTask; }
    public void setScannedInTask(Boolean scannedInTask) { this.scannedInTask = scannedInTask; }

    public String getScanType() { return scanType; }
    public void setScanType(String scanType) { this.scanType = scanType; }

    public String getCheckResult() { return checkResult; }
    public void setCheckResult(String checkResult) { this.checkResult = checkResult; }

    public Integer getTaskScanCount() { return taskScanCount; }
    public void setTaskScanCount(Integer taskScanCount) { this.taskScanCount = taskScanCount; }

    public Integer getTaskDiffCount() { return taskDiffCount; }
    public void setTaskDiffCount(Integer taskDiffCount) { this.taskDiffCount = taskDiffCount; }
}
