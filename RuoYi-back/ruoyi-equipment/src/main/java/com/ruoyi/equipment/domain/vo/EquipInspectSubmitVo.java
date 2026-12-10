package com.ruoyi.equipment.domain.vo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 手机扫码端 · 点检提交入参
 *
 * @author ruoyi
 */
@Data
public class EquipInspectSubmitVo implements Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;

    /** 资产编号（扫码得到） */
    private String assetNo;

    /** 当前所在位置码（可选，用于记录点检发生地） */
    private String locationCode;

    /** 点检项作答 */
    private List<Answer> answers = new ArrayList<>();

    /** 现场照片相对路径 */
    private List<String> photos = new ArrayList<>();

    /** 备注 */
    private String remark;

    /** 终端标识（如 iPhone / PDA） */
    private String terminal;

    @Data
    public static class Answer implements Serializable
    {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long itemId;

        /** 勾选结果（0正常 1异常），数值项可为空 */
        private String result;

        /** 数值项录入值 */
        private BigDecimal value;
    }
}
