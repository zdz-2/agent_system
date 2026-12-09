package com.ruoyi.equipment.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 设备盘点任务对象 equip_check_task
 *
 * @author ruoyi
 */
@Data
public class EquipCheckTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;

    /** 任务编号 */
    private String taskNo;

    /** 任务名称 */
    private String taskName;

    /** 盘点工厂（空=全部） */
    private String plant;

    /** 范围类型（1全量 2按位置 3按部门） */
    private String scopeType;

    /** 范围取值（位置ID串/部门编码串） */
    private String scopeValue;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 状态（0待开始 1进行中 2已完成 3已关闭） */
    private String status;

    /** 计划台数 */
    private Integer planCount;

    /** 已扫台数 */
    private Integer scanCount;

    /** 差异台数 */
    private Integer diffCount;
}
