package com.ruoyi.equipment.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.equipment.domain.EquipInspectItem;
import com.ruoyi.equipment.domain.EquipInspectRecord;
import com.ruoyi.equipment.domain.vo.EquipInspectSubmitVo;
import com.ruoyi.equipment.domain.vo.EquipInspectVo;

/**
 * 设备点检 服务层
 *
 * @author ruoyi
 */
public interface IEquipInspectService
{
    // ---- 点检标准 ----

    List<EquipInspectItem> selectItemList(EquipInspectItem item);

    EquipInspectItem selectItemById(Long itemId);

    int insertItem(EquipInspectItem item);

    int updateItem(EquipInspectItem item);

    int deleteItem(Long[] itemIds);

    /** Excel 批量导入点检标准，返回成功条数 */
    int importItems(List<EquipInspectItem> list, String operName);

    // ---- 扫码点检 ----

    /** 扫码取设备视图（含本次应做的点检项） */
    EquipInspectVo getDeviceView(String code);

    /** 提交点检，异常自动派生维修工单 */
    EquipInspectVo submitInspect(EquipInspectSubmitVo vo, String operator, String terminal);

    // ---- 点检记录 ----

    List<EquipInspectRecord> selectRecordList(EquipInspectRecord record);

    EquipInspectRecord selectRecordById(Long recordId);

    Map<String, Object> getStats();
}
