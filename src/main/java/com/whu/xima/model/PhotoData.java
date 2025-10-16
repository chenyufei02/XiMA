package com.whu.xima.model; // 确保是 model 包

import java.io.File;
import java.time.LocalDate;

/**
 * 照片数据模型类 (一个数据 "收纳盒")
 *
 * 这个类的作用是，把从一张照片元数据中解析出来的、我们关心的所有信息，
 * 有条理地存储在一个 Java 对象中。
 * 这样做的好处是，后续我们可以很方便地传递和处理这些结构化的数据，
 * 而不是去处理混乱的原始字符串。
 */
public class PhotoData {

    /**
     * 枚举类型，用来清晰地表示这张照片是测量楼顶(H1)还是地面(H2)。
     * 使用枚举比使用简单的字符串 "h1" 或 "h2" 更安全、更规范。
     */
    public enum MeasurementType {
        H1_ROOF, // 测量楼顶
        H2_GROUND, // 测量地面
        UNKNOWN  // 未知或无法判断
    }

    // --- 类的属性 ---
    // 我们把从照片中解析出的每一个关键信息，都定义成一个属性（变量）

    private final File sourceFile; // 照片的原始文件
    private final LocalDate captureDate; // 拍摄日期 (我们只关心年月日，所以用 LocalDate)
    private final MeasurementType type; // 测量的类型 (H1 还是 H2)
    private final double distance; // 激光测距的距离 (LRFTargetDistance)
    private final double absoluteAltitude; // 目标的绝对高度 (LRFTargetAbsAlt)
    private final double latitude; // 目标的纬度 (LRFTargetLat)
    private final double longitude; // 目标的经度 (LRFTargetLon)

    /**
     * 这是 PhotoData 类的构造方法。
     * 当我们创建一个新的 PhotoData 对象时，必须把所有需要的信息都提供给它。
     */
    public PhotoData(File sourceFile, LocalDate captureDate, MeasurementType type, double distance,
                     double absoluteAltitude, double latitude, double longitude) {
        this.sourceFile = sourceFile;
        this.captureDate = captureDate;
        this.type = type;
        this.distance = distance;
        this.absoluteAltitude = absoluteAltitude;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // --- Getter 方法 ---
    // 我们通过这些公开的 "get" 方法来安全地获取这个对象内部存储的数据。

    public LocalDate getCaptureDate() {
        return captureDate;
    }

    public MeasurementType getType() {
        return type;
    }

    public double getDistance() {
        return distance;
    }

    /**
     * 重写 toString() 方法。
     * 这是一个小技巧，让我们在打印这个对象时，能输出一段有意义、可读性强的文本。
     * 这在调试时非常有用。
     */
    @Override
    public String toString() {
        return String.format(
            "照片: %s [日期: %s, 类型: %s, 距离: %.2f米]",
            sourceFile.getName(), captureDate, type, distance
        );
    }
}