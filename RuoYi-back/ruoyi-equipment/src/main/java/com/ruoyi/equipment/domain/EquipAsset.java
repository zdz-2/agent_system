package com.ruoyi.equipment.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 设备资产对象 equip_asset
 *
 * 字段分区约定：
 * 1) sap_* 前缀字段为 SAP 固定资产同步镜像，月度导入时整体刷新；
 * 2) location_id / check_status / last_check_* 为本系统维护，导入时绝不覆盖。
 *
 * @author ruoyi
 */
public class EquipAsset extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 资产ID */
    private Long assetId;

    /** 资产主编号 */
    @Excel(name = "资产主编号")
    private String mainNo;

    /** 资产子编号 */
    @Excel(name = "资产子编号")
    private String subNo;

    /** 资产编号全码（主编号 + 子编号），扫码主键 */
    private String assetNo;

    /** 公司代码 */
    @Excel(name = "公司代码")
    private String companyCode;

    /** 公司名称 */
    @Excel(name = "公司代码名称")
    private String companyName;

    /** 资产分类编码 */
    @Excel(name = "资产分类")
    private String assetClass;

    /** 资产分类名称 */
    @Excel(name = "资产分类名称")
    private String assetClassName;

    /** 资产描述 */
    @Excel(name = "资产描述")
    private String assetDesc;

    /** 型号规格 */
    @Excel(name = "型号规格")
    private String modelSpec;

    /** 序列号 */
    @Excel(name = "序列号(发票号码)")
    private String serialNo;

    /** 资产购买类型 */
    @Excel(name = "资产购买类型")
    private String purchaseType;

    /** 工厂 */
    @Excel(name = "工厂")
    private String plant;

    /** 成本中心 */
    @Excel(name = "成本中心")
    private String costCenter;

    /** 成本中心名称 */
    @Excel(name = "成本中心名称")
    private String costCenterName;

    /** 保管部门 */
    @Excel(name = "责任成本中心(保管部门)")
    private String keeperDept;

    /** 保管部门名称 */
    @Excel(name = "责任成本中心名称")
    private String keeperDeptName;

    /** 保管人姓名 */
    @Excel(name = "保管人姓名")
    private String keeperName;

    /** SAP 资产状态描述 */
    @Excel(name = "资产状态描述")
    private String statusDesc;

    /** 数量 */
    @Excel(name = "数量")
    private BigDecimal quantity;

    /** 计量单位 */
    @Excel(name = "计量单位")
    private String unit;

    /** 资产资本化日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date capitalDate;

    /** 购置成本 */
    private BigDecimal originalValue;

    /** SAP 资产位置编码 */
    @Excel(name = "资产位置")
    private String sapLocationCode;

    /** SAP 位置名称 */
    @Excel(name = "位置名称")
    private String sapLocationName;

    /** SAP 室(房间) */
    @Excel(name = "室(房间)")
    private String sapRoom;

    /** SAP 同步时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sapSyncTime;

    /** 精细位置ID（本系统维护） */
    private Long locationId;

    /** 精细位置码（联表输出） */
    private String locationCode;

    /** 精细位置名称（联表输出） */
    private String locationName;

    /** 核对状态（0未核对 1已核对 2盘亏 3位置不符） */
    private String checkStatus;

    /** 最后核对时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastCheckTime;

    /** 最后核对人 */
    private String lastCheckBy;

    /** 最后核对任务ID */
    private Long lastCheckTask;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public String getMainNo() { return mainNo; }
    public void setMainNo(String mainNo) { this.mainNo = mainNo; }

    public String getSubNo() { return subNo; }
    public void setSubNo(String subNo) { this.subNo = subNo; }

    public String getAssetNo() { return assetNo; }
    public void setAssetNo(String assetNo) { this.assetNo = assetNo; }

    public String getCompanyCode() { return companyCode; }
    public void setCompanyCode(String companyCode) { this.companyCode = companyCode; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getAssetClass() { return assetClass; }
    public void setAssetClass(String assetClass) { this.assetClass = assetClass; }

    public String getAssetClassName() { return assetClassName; }
    public void setAssetClassName(String assetClassName) { this.assetClassName = assetClassName; }

    public String getAssetDesc() { return assetDesc; }
    public void setAssetDesc(String assetDesc) { this.assetDesc = assetDesc; }

    public String getModelSpec() { return modelSpec; }
    public void setModelSpec(String modelSpec) { this.modelSpec = modelSpec; }

    public String getSerialNo() { return serialNo; }
    public void setSerialNo(String serialNo) { this.serialNo = serialNo; }

    public String getPurchaseType() { return purchaseType; }
    public void setPurchaseType(String purchaseType) { this.purchaseType = purchaseType; }

    public String getPlant() { return plant; }
    public void setPlant(String plant) { this.plant = plant; }

    public String getCostCenter() { return costCenter; }
    public void setCostCenter(String costCenter) { this.costCenter = costCenter; }

    public String getCostCenterName() { return costCenterName; }
    public void setCostCenterName(String costCenterName) { this.costCenterName = costCenterName; }

    public String getKeeperDept() { return keeperDept; }
    public void setKeeperDept(String keeperDept) { this.keeperDept = keeperDept; }

    public String getKeeperDeptName() { return keeperDeptName; }
    public void setKeeperDeptName(String keeperDeptName) { this.keeperDeptName = keeperDeptName; }

    public String getKeeperName() { return keeperName; }
    public void setKeeperName(String keeperName) { this.keeperName = keeperName; }

    public String getStatusDesc() { return statusDesc; }
    public void setStatusDesc(String statusDesc) { this.statusDesc = statusDesc; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Date getCapitalDate() { return capitalDate; }
    public void setCapitalDate(Date capitalDate) { this.capitalDate = capitalDate; }

    public BigDecimal getOriginalValue() { return originalValue; }
    public void setOriginalValue(BigDecimal originalValue) { this.originalValue = originalValue; }

    public String getSapLocationCode() { return sapLocationCode; }
    public void setSapLocationCode(String sapLocationCode) { this.sapLocationCode = sapLocationCode; }

    public String getSapLocationName() { return sapLocationName; }
    public void setSapLocationName(String sapLocationName) { this.sapLocationName = sapLocationName; }

    public String getSapRoom() { return sapRoom; }
    public void setSapRoom(String sapRoom) { this.sapRoom = sapRoom; }

    public Date getSapSyncTime() { return sapSyncTime; }
    public void setSapSyncTime(Date sapSyncTime) { this.sapSyncTime = sapSyncTime; }

    public Long getLocationId() { return locationId; }
    public void setLocationId(Long locationId) { this.locationId = locationId; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getCheckStatus() { return checkStatus; }
    public void setCheckStatus(String checkStatus) { this.checkStatus = checkStatus; }

    public Date getLastCheckTime() { return lastCheckTime; }
    public void setLastCheckTime(Date lastCheckTime) { this.lastCheckTime = lastCheckTime; }

    public String getLastCheckBy() { return lastCheckBy; }
    public void setLastCheckBy(String lastCheckBy) { this.lastCheckBy = lastCheckBy; }

    public Long getLastCheckTask() { return lastCheckTask; }
    public void setLastCheckTask(Long lastCheckTask) { this.lastCheckTask = lastCheckTask; }

    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }
}
