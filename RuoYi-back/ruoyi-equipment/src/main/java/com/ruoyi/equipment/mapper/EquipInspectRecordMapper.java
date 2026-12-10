package com.ruoyi.equipment.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.equipment.domain.EquipInspectRecord;

/**
 * 点检记录 Mapper
 *
 * @author ruoyi
 */
public interface EquipInspectRecordMapper
{
    List<EquipInspectRecord> selectRecordList(EquipInspectRecord record);

    EquipInspectRecord selectRecordById(Long recordId);

    EquipInspectRecord selectLastByAsset(String assetNo);

    int insertRecord(EquipInspectRecord record);

    /** 异常自动派单后回填记录上的工单号 */
    int updateOrderId(@Param("recordId") Long recordId, @Param("orderId") Long orderId);

    Map<String, Object> selectStats();
}
