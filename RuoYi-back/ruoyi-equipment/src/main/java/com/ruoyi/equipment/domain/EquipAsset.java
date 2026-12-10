package com.ruoyi.equipment.domain;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 设备资产对象 equip_asset
 *
 * 字段分区约定：
 * 1) sap_* 前缀字段为 SAP 固定资产同步镜像，月度导入时整体刷新；
 * 2) location_id / check_status / last_check_* 为本系统维护，导入时绝不覆盖。
 *
 * @author ruoyi
 */
@Data
public class EquipAsset extends BaseEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 资产主编号
     */
    @Excel(name = "资产主编号")
    private String mainNo;

    /**
     * 资产子编号
     */
    @Excel(name = "资产子编号")
    private String subNo;

    /**
     * 资产编号全码（主编号 + 子编号），扫码主键
     */
    private String assetNo;

    /**
     * 公司代码
     */
    @Excel(name = "公司代码")
    private String companyCode;

    /**
     * 公司名称
     */
    @Excel(name = "公司代码名称")
    private String companyName;

    /**
     * 资产分类编码
     */
    @Excel(name = "资产分类")
    private String assetClass;

    /**
     * 资产分类名称
     */
    @Excel(name = "资产分类名称")
    private String assetClassName;

    /**
     * 资产描述
     */
    @Excel(name = "资产描述")
    private String assetDesc;

    /**
     * 设备名称（英文，本系统维护）
     */
    private String nameEn;

    /**
     * 设备名称（越南语，本系统维护）
     */
    private String nameVi;

    /**
     * 型号规格
     */
    @Excel(name = "型号规格")
    private String modelSpec;

    /**
     * 序列号
     */
    @Excel(name = "序列号(发票号码)")
    private String serialNo;

    /**
     * 资产购买类型
     */
    @Excel(name = "资产购买类型")
    private String purchaseType;

    /**
     * 工厂
     */
    @Excel(name = "工厂")
    private String plant;

    /**
     * 成本中心
     */
    @Excel(name = "成本中心")
    private String costCenter;

    /**
     * 成本中心名称
     */
    @Excel(name = "成本中心名称")
    private String costCenterName;

    /**
     * 保管部门
     */
    @Excel(name = "责任成本中心(保管部门)")
    private String keeperDept;

    /**
     * 保管部门名称
     */
    @Excel(name = "责任成本中心名称")
    private String keeperDeptName;

    /**
     * 保管人姓名
     */
    @Excel(name = "保管人姓名")
    private String keeperName;

    /**
     * SAP 资产状态描述
     */
    @Excel(name = "资产状态描述")
    private String statusDesc;

    /**
     * 数量
     */
    @Excel(name = "数量")
    private BigDecimal quantity;

    /**
     * 计量单位
     */
    @Excel(name = "计量单位")
    private String unit;

    /**
     * 资产资本化日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date capitalDate;

    /**
     * 购置成本
     */
    private BigDecimal originalValue;

    /**
     * SAP 资产位置编码
     */
    @Excel(name = "资产位置")
    private String sapLocationCode;

    /**
     * SAP 位置名称
     */
    @Excel(name = "位置名称")
    private String sapLocationName;

    /**
     * SAP 室(房间)
     */
    @Excel(name = "室(房间)")
    private String sapRoom;

    /**
     * SAP 同步时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sapSyncTime;

    /**
     * 精细位置ID（本系统维护）
     */
    private Long locationId;

    /**
     * 精细位置码（联表输出）
     */
    private String locationCode;

    /**
     * 精细位置名称（联表输出）
     */
    private String locationName;

    /**
     * 核对状态（0未核对 1已核对 2盘亏 3位置不符）
     */
    private String checkStatus;

    /**
     * 设备运行状态（0正常 1待修/维修中 2停用）
     *
     * 与盘点维度 check_status 相互独立：一台设备可以"已核对"同时"待修"。
     */
    private String devStatus;

    /**
     * 是否纳入点检（0否 1是）
     */
    private String inspectFlag;

    /**
     * 最近点检时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastInspectTime;

    /**
     * 最近点检结果（0正常 1异常）
     */
    private String lastInspectResult;

    /**
     * 最后核对时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastCheckTime;

    /**
     * 最后核对人
     */
    private String lastCheckBy;

    /**
     * 最后核对任务ID
     */
    private Long lastCheckTask;

    /**
     * 删除标志（0存在 2删除）
     */
    private String delFlag;

}
