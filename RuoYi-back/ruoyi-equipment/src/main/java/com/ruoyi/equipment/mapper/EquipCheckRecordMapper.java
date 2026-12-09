package com.ruoyi.equipment.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.equipment.domain.EquipCheckRecord;

/**
 * 设备盘点记录 Mapper 接口
 *
 * @author ruoyi
 */
public interface EquipCheckRecordMapper
{
    /** 条件查询盘点记录 */
    public List<EquipCheckRecord> selectRecordList(EquipCheckRecord record);

    /** 查询某任务下某资产是否已扫（幂等判断） */
    public EquipCheckRecord selectRecordByTaskAsset(@Param("taskId") Long taskId, @Param("assetNo") String assetNo);

    /**
     * 新增记录
     */
    public void insertRecord(EquipCheckRecord record);

    /** 统计任务已扫台数 */
    public int countScanByTask(Long taskId);

    /** 统计任务差异台数（位置不符 + 盘盈 + 待报废） */
    public int countDiffByTask(Long taskId);
}
