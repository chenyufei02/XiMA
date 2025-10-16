package com.whu.xima.controller; // 确保是你的 controller 包

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.net.URL;

/**
 * 主界面的控制器。
 * 负责处理 primary.fxml 中定义的所有用户交互。
 */
public class PrimaryController {

    @FXML
    private BorderPane mainContentPane;

    /**
     * initialize 方法是一个特殊的方法，在主界面加载完成后会自动被调用。
     * --- 核心修改 ---
     * 我们将加载子界面的逻辑从按钮点击事件中移动到了这里。
     * 这样，程序一启动，就会自动加载并显示“进度对比”界面。
     */
    @FXML
    private void initialize() {
        System.out.println("主窗口已加载，正在设置默认界面...");
        // 默认加载“进度对比”界面
        loadSubScene("progress_comparison.fxml");
    }

    /**
     * 当 "进度对比" 按钮被点击时执行。
     * （是的，我们把之前“数据处理”按钮的方法名改了，让它和界面对应起来）
     */
    @FXML
    private void handleProgressCompareButton() {
        System.out.println("“进度对比”按钮被点击了！");
        loadSubScene("progress_comparison.fxml");
    }

    /**
     * 当 "项目配置" 按钮被点击时执行。
     */
    @FXML
    private void handleProjectConfigButton() {
        System.out.println("“项目配置”按钮被点击了！");
        loadSubScene("project_config.fxml");
    }


    /**
     * 辅助方法，专门用来加载子界面并显示在中心区域。
     * @param fxmlFileName 要加载的 fxml 文件的名字
     */
    private void loadSubScene(String fxmlFileName) {
        try {
            URL fxmlUrl = getClass().getResource("/com/whu/xima/" + fxmlFileName);

            if (fxmlUrl == null) {
                System.err.println("错误：无法在 resources 目录下找到子界面文件: " + fxmlFileName);
                return;
            }

            Parent subSceneRoot = FXMLLoader.load(fxmlUrl);
            mainContentPane.setCenter(subSceneRoot);

        } catch (IOException e) {
            System.err.println("加载子界面时发生 IO 异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}