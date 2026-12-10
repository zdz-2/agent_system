package com.ruoyi.equipment.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.ruoyi.equipment.domain.EquipAsset;

/**
 * 设备二维码标签生成：500 x 300 px 单张 PNG，批量打包为 ZIP
 *
 * 版面：左侧二维码（内容为资产编号全码），右侧资产编号 / 设备名称 / 安装位置
 * 用于 20A3 等工厂资产标签补打、线体设备现场张贴
 *
 * @author ruoyi
 */
public class EquipQrLabelUtil
{
    private static final int WIDTH = 500;

    private static final int HEIGHT = 300;

    private static final int QR_SIZE = 210;

    private static final int QR_X = 22;

    private static final int QR_Y = 45;

    private static final int TEXT_X = 268;

    private static final int TEXT_WIDTH = 210;

    private static final String FONT_NAME = pickCjkFont();

    private static final Color INK = new Color(0x0b1524);

    private static final Color INK_2 = new Color(0x43536b);

    private static final Color INK_3 = new Color(0x8697ad);

    private static final Color LINE = new Color(0xc9d3e3);

    private EquipQrLabelUtil()
    {
    }

    /**
     * 批量生成标签并打包
     *
     * @param assets 设备列表
     * @return ZIP 字节流
     */
    public static byte[] zip(List<EquipAsset> assets) throws IOException
    {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(bos, StandardCharsets.UTF_8))
        {
            for (EquipAsset asset : assets)
            {
                String code = asset.getAssetNo() != null && !asset.getAssetNo().isEmpty()
                        ? asset.getAssetNo() : String.valueOf(asset.getAssetId());
                BufferedImage image = render(asset, code);
                String entryName = code.replaceAll("[\\\\/:*?\"<>|]", "_") + ".png";
                zos.putNextEntry(new ZipEntry(entryName));
                ImageIO.write(image, "png", zos);
                zos.closeEntry();
            }
        }
        return bos.toByteArray();
    }

    /** 单张标签渲染 */
    public static BufferedImage render(EquipAsset asset, String code) throws IOException
    {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try
        {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(LINE);
            g.drawRect(1, 1, WIDTH - 3, HEIGHT - 3);

            drawQr(g, code);

            g.setColor(LINE);
            g.drawLine(252, 34, 252, HEIGHT - 34);

            int y = 76;
            g.setColor(INK);
            g.setFont(new Font(FONT_NAME, Font.BOLD, 20));
            g.drawString(code, TEXT_X, y);

            g.setFont(new Font(FONT_NAME, Font.PLAIN, 13));
            g.setColor(INK_2);
            y += 26;
            g.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
            g.setColor(INK_2);
            y += 26;
            y = drawWrapped(g, firstNonBlank(asset.getAssetDesc(), asset.getAssetClassName(), "-"), TEXT_X, y, TEXT_WIDTH, 12, 18, 3);

            String location = firstNonBlank(asset.getLocationName(), asset.getSapLocationName(), asset.getSapRoom(),
                    asset.getKeeperDeptName(), "-");
            g.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
            g.setColor(INK_3);
            g.drawString(ellipsis(g, "位置 " + location, TEXT_WIDTH + 6), TEXT_X, Math.min(y + 26, HEIGHT - 50));

            g.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
            g.setColor(INK_3);
            g.drawString(firstNonBlank(asset.getPlant(), "TE 设备点检"), TEXT_X, HEIGHT - 26);
        }
        finally
        {
            g.dispose();
        }
        return image;
    }

    private static void drawQr(Graphics2D g, String content) throws IOException
    {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 1);
        try
        {
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE, hints);
            g.setColor(INK);
            for (int x = 0; x < matrix.getWidth(); x++)
            {
                for (int y = 0; y < matrix.getHeight(); y++)
                {
                    if (matrix.get(x, y))
                    {
                        g.fillRect(QR_X + x, QR_Y + y, 1, 1);
                    }
                }
            }
        }
        catch (Exception e)
        {
            throw new IOException("二维码生成失败：" + content, e);
        }
        g.setColor(INK_3);
        g.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        String tip = "扫码点检 / 查资产";
        FontMetrics fm = g.getFontMetrics();
        int tipX = QR_X + (QR_SIZE - fm.stringWidth(tip)) / 2;
        g.drawString(tip, tipX, QR_Y + QR_SIZE + 22);
    }

    /** 按宽度折行，最多 maxLines 行，超出以 … 结尾 */
    private static int drawWrapped(Graphics2D g, String text, int x, int y, int width, int size, int lineHeight, int maxLines)
    {
        FontMetrics fm = g.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);
            if (fm.stringWidth(line.toString() + c) > width)
            {
                lines++;
                if (lines >= maxLines)
                {
                    g.drawString(ellipsis(g, line.toString(), width), x, y);
                    return y + lineHeight * (maxLines - 1);
                }
                g.drawString(line.toString(), x, y);
                y += lineHeight;
                line.setLength(0);
            }
            line.append(c);
        }
        if (!line.isEmpty())
        {
            g.drawString(line.toString(), x, y);
            y += lineHeight;
        }
        return y;
    }

    private static String ellipsis(Graphics2D g, String text, int width)
    {
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(text) <= width)
        {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && fm.stringWidth(cut + "…") > width)
        {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "…";
    }

    private static String firstNonBlank(String... values)
    {
        for (String v : values)
        {
            if (v != null && !v.trim().isEmpty())
            {
                return v.trim();
            }
        }
        return "";
    }

    /** 选一个能显示中文与越南语声调的复合字体；物理字体（雅黑等）缺声调字形会出现方框 */
    private static String pickCjkFont()
    {
        return Font.DIALOG;
    }
}
