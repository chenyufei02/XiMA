package com.whu.xima.controller; // 确保是你的 controller 包

import com.whu.xima.model.PhotoData; // 导入我们刚刚创建的 PhotoData 模型类
import org.apache.commons.imaging.ImageReadException;
import org.apache.commons.imaging.Imaging;
import org.apache.commons.imaging.common.ImageMetadata;
import org.apache.commons.imaging.formats.jpeg.JpegImageMetadata;
import org.apache.commons.imaging.formats.tiff.TiffField;
import org.apache.commons.imaging.formats.tiff.TiffImageMetadata;
import org.apache.commons.imaging.formats.tiff.constants.ExifTagConstants;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 照片处理器（最终修正版）
 * 修正了 XMP 数据的解析逻辑，以正确处理 DJI 的属性格式。
 */
public class PhotoProcessor {

    private static final DateTimeFormatter EXIF_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss");

    public Optional<PhotoData> process(File imageFile) {
        try {
            final ImageMetadata metadata = Imaging.getMetadata(imageFile);

            if (!(metadata instanceof JpegImageMetadata)) {
                System.err.println("跳过文件: " + imageFile.getName() + " (非JPEG格式)");
                return Optional.empty();
            }

            final JpegImageMetadata jpegMetadata = (JpegImageMetadata) metadata;
            final TiffImageMetadata exif = jpegMetadata.getExif();
            final String xmpXml = Imaging.getXmpXml(imageFile);

            // 1. 解析日期 (保持不变)
            LocalDate captureDate = null;
            if (exif != null) {
                final TiffField dateField = exif.findField(ExifTagConstants.EXIF_TAG_DATE_TIME_ORIGINAL);
                if (dateField != null) {
                    captureDate = LocalDateTime.parse(dateField.getStringValue(), EXIF_DATE_FORMATTER).toLocalDate();
                }
            }
             // 如果EXIF中没有日期，可以添加一个从XMP中解析日期的备用方案，但我们暂时先专注于解决核心问题。

            // 2. 使用修正后的方法解析XMP数据
            double distance = parseXmpAttributeAsDouble(xmpXml, "drone-dji:LRFTargetDistance");
            double latitude = parseXmpAttributeAsDouble(xmpXml, "drone-dji:LRFTargetLat");
            double longitude = parseXmpAttributeAsDouble(xmpXml, "drone-dji:LRFTargetLon");
            double absAltitude = parseXmpAttributeAsDouble(xmpXml, "drone-dji:LRFTargetAbsAlt");

            // 3. 数据有效性检查
            if (captureDate == null || distance == -1) {
                 System.err.println("跳过文件: " + imageFile.getName() + " (缺少关键元数据: 日期=" + captureDate + ", 距离=" + distance + ")");
                return Optional.empty();
            }

            // 4. 创建并返回 PhotoData 对象
            PhotoData.MeasurementType type = PhotoData.MeasurementType.UNKNOWN;
            PhotoData data = new PhotoData(imageFile, captureDate, type, distance, absAltitude, latitude, longitude);
            return Optional.of(data);

        } catch (Exception e) {
            System.err.println("处理文件 " + imageFile.getName() + " 时发生严重错误: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * --- 核心修正 ---
     * 全新的辅助方法，专门用于从XMP XML字符串中查找并解析“属性”。
     * 它使用正则表达式来匹配 tagName="value" 这种格式。
     * @param xmpXml 完整的XMP XML字符串
     * @param attributeName 要查找的属性名 (例如 "drone-dji:LRFTargetDistance")
     * @return 解析出的 double 数字，如果找不到或解析失败，则返回 -1
     */
    private double parseXmpAttributeAsDouble(String xmpXml, String attributeName) {
        if (xmpXml == null) {
            return -1;
        }

        // 正则表达式: 匹配 attributeName="任意字符除了引号"
        // 例如: drone-dji:LRFTargetDistance="112.087"
        Pattern pattern = Pattern.compile(attributeName + "=\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(xmpXml);

        if (matcher.find()) {
            // matcher.group(1) 获取的是第一个括号里匹配到的内容，也就是引号里的值
            String valueStr = matcher.group(1);
            try {
                return Double.parseDouble(valueStr);
            } catch (NumberFormatException e) {
                return -1; // 如果引号里的内容不是数字，返回-1
            }
        }

        return -1; // 如果没有匹配到这个属性，返回-1
    }
}