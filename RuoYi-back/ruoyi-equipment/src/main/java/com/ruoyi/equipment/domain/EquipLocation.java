package com.ruoyi.equipment.domain;

import java.util.ArrayList;
import java.util.List;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 设备位置对象 equip_location
 *
 * 位置码（location_code）即贴在房间/机柜/工位上的二维码内容，
 * 现场扫码后用它把资产绑定到具体位置。
 *
 * @author ruoyi
 */
@Data
public class EquipLocation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 位置ID */
    private Long locationId;

    /** 父位置ID */
    private Long parentId;

    /** 祖级列表 */
    private String ancestors;

    /** 位置码（二维码内容） */
    private String locationCode;

    /** 位置名称 */
    private String locationName;

    /** 类型（1厂区 2楼栋 3楼层 4区域/线体 5工位/机架） */
    private String locationType;

    /** 显示顺序 */
    private Integer orderNum;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    /** 子位置 */
    private List<EquipLocation> children = new ArrayList<>();

    /** 该位置下资产台数（统计用） */
    private Integer assetCount;
}
