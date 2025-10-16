// 文件: App.java
package com.whu.xima;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlLocation = getClass().getResource("primary.fxml");  // 找设计图
        if (fxmlLocation == null) {
            System.err.println("错误: 找不到 FXML 文件 'primary.fxml'。请检查文件是否在正确的 resources 目录下。");
            return;
        }
        Parent root = FXMLLoader.load(fxmlLocation);  // 加载所有的设计图内容并作为一个整体返回保存
        Scene scene = new Scene(root, 640, 480);   // 为界面整体创建一个布景
        stage.setTitle("进度管控程序");
        stage.setScene(scene);   // 把创建好的布景放到空的stage上去
        stage.show();  // 拉开大幕 展现stage上的一切
    }

    public static void main(String[] args) {
        launch();
    }
}