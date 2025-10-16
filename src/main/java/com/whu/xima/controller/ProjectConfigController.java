package com.whu.xima.controller; // 确保是你的 controller 包

import com.whu.xima.service.ConfigManager; // 导入我们刚刚创建的“配置管家”
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;

import java.io.File;

/**
 * “项目配置”界面的专属控制器（升级版）。
 * 实现了配置的加载和保存功能。
 */
public class ProjectConfigController {

    // --- FXML 控件关联 ---
    @FXML
    private TextField photoFolderPathField;

    @FXML
    private TextArea boundaryCoordinatesArea;

    // 获取我们唯一的“配置管家”实例
    private final ConfigManager configManager = ConfigManager.getInstance();

    // --- 按钮事件处理方法 ---

    @FXML
    private void handleSelectPhotoFolder() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("请选择包含无人机照片的根文件夹");
        File selectedDirectory = directoryChooser.showDialog(photoFolderPathField.getScene().getWindow());
        if (selectedDirectory != null) {
            photoFolderPathField.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    private void handleSyncBoundary() {
        System.out.println("“从司空2同步范围”按钮被点击了！");
        boundaryCoordinatesArea.setText("同步功能正在开发中...\n");
        // TODO: 实现调用大疆 OpenAPI 的逻辑
    }

    /**
     * --- 核心修改 1: 实现保存逻辑 ---
     * 对应 "保存所有配置" 按钮的 onAction 事件。
     */
    @FXML
    private void handleSaveConfig() {
        // 1. 从界面上的文本框获取当前的路径
        String photoPath = photoFolderPathField.getText();
        String boundaryData = boundaryCoordinatesArea.getText();

        // 2. 使用“配置管家”来设置这些属性（这只是在内存中更新）
        configManager.setProperty(ConfigManager.KEY_PHOTO_FOLDER_PATH, photoPath);
        configManager.setProperty(ConfigManager.KEY_BOUNDARY_DATA, boundaryData);

        // 3. 命令“配置管家”将所有内存中的配置，一次性写入到硬盘文件里
        configManager.saveProperties();

        // 4. 给用户一个友好的提示，告诉他保存成功了
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("操作成功");
        alert.setHeaderText(null);
        alert.setContentText("配置已成功保存！");
        alert.showAndWait();
    }

    /**
     * --- 核心修改 2: 实现加载逻辑 ---
     * initialize 方法，当这个界面被加载后会自动调用。
     */
    @FXML
    private void initialize() {
        System.out.println("项目配置界面已加载，正在加载已有配置...");
        // 1. 命令“配置管家”去加载文件（虽然在构造时已经加载过，但再次调用更保险）
        configManager.loadProperties();

        // 2. 使用“配置管家”获取已保存的配置项。
        //    getProperty(key, "") 的意思是：如果找不到这个配置项，就返回一个空字符串，而不是 null，这样更安全。
        String savedPath = configManager.getProperty(ConfigManager.KEY_PHOTO_FOLDER_PATH, "");
        String savedBoundary = configManager.getProperty(ConfigManager.KEY_BOUNDARY_DATA, "");

        // 3. 将加载到的配置信息，显示在界面的文本框中。
        photoFolderPathField.setText(savedPath);
        boundaryCoordinatesArea.setText(savedBoundary);
    }
}