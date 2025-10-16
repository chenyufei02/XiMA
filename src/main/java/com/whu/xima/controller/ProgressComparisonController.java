package com.whu.xima.controller; // 确保是你的 controller 包

import com.whu.xima.model.PhotoData;
import com.whu.xima.service.ConfigManager;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * “进度对比”界面的专属控制器。
 * 负责处理数据刷新逻辑，并更新图表。
 */
public class ProgressComparisonController {

    // --- FXML 控件关联 ---
    @FXML
    private LineChart<Number, Number> progressChart;

    @FXML
    private TextArea logTextArea; // 新增的日志区域的关联

    // --- Service 实例 ---
    private final ConfigManager configManager = ConfigManager.getInstance();
    private final PhotoProcessor photoProcessor = new PhotoProcessor();

    /**
     * @FXML 注解，这个方法对应 FXML 文件里 "刷新数据" 按钮的 onAction 事件。
     * 这是我们程序的核心功能入口。
     */
    @FXML
    private void handleRefreshData() {
        logTextArea.clear(); // 每次刷新前，先清空之前的日志
        logTextArea.appendText("开始刷新数据...\n");

        // 1. 从“配置管家”获取已保存的照片文件夹路径
        String folderPath = configManager.getProperty(ConfigManager.KEY_PHOTO_FOLDER_PATH);

        // 2. 检查路径是否有效
        if (folderPath == null || folderPath.isEmpty()) {
            logTextArea.appendText("错误：尚未配置照片文件夹路径！\n请先在“项目配置”界面设置路径并保存。\n");
            // 弹窗提示用户
            showAlert("错误", "请先在“项目配置”中设置照片文件夹路径！");
            return;
        }

        File directory = new File(folderPath);
        if (!directory.isDirectory()) {
            logTextArea.appendText("错误：配置的路径不是一个有效的文件夹！\n路径: " + folderPath + "\n");
            showAlert("错误", "配置的文件夹路径无效！");
            return;
        }

        // 3. 遍历文件夹并处理照片
        File[] imageFiles = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".jpeg"));

        if (imageFiles == null || imageFiles.length == 0) {
            logTextArea.appendText("在指定文件夹中没有找到任何图片文件。\n");
            return;
        }

        logTextArea.appendText("在 " + directory.getName() + " 中找到 " + imageFiles.length + " 个图片文件，开始处理...\n\n");

        // 创建一个列表，用来收集所有成功解析出的 PhotoData 对象
        List<PhotoData> allPhotoData = new ArrayList<>();

        // 4. 使用 PhotoProcessor 处理每一张照片
        for (File imageFile : imageFiles) {
            Optional<PhotoData> photoDataOptional = photoProcessor.process(imageFile);
            photoDataOptional.ifPresent(photoData -> {
                // 如果成功解析，就将 PhotoData 对象添加到我们的列表中
                allPhotoData.add(photoData);
                // 并在日志区打印出来
                logTextArea.appendText("成功解析: " + photoData.toString() + "\n");
            });
        }

        logTextArea.appendText("\n--- 所有文件处理完毕 ---\n");
        logTextArea.appendText("总共成功解析了 " + allPhotoData.size() + " 张照片的数据。\n");

        // TODO: 下一步将在这里对 allPhotoData 列表进行分类、分组和计算。
    }

    @FXML
    private void handleRefreshChart() {
        logTextArea.appendText("“刷新图表”功能正在开发中...\n");
        // TODO: 实现图表绘制逻辑
    }

    @FXML
    private void initialize() {
        logTextArea.setText("欢迎使用进度监控程序！\n请点击“刷新数据”按钮开始。");
    }

    /**
     * 一个简单的辅助方法，用于弹出一个提示框。
     * @param title 弹窗的标题
     * @param message 弹窗显示的内容
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}