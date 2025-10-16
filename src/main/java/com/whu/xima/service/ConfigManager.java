package com.whu.xima.service; // 确保是 service 包

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * 配置管家 (ConfigManager)
 * 这是一个单例类，意味着在整个程序中，我们只会有一个“配置管家”的实例。
 * 它负责所有与配置文件相关的读取和保存操作。
 */
public class ConfigManager {

    // --- 常量定义 ---
    // 定义配置文件存放的文件夹名和文件名
    private static final String CONFIG_DIR = ".XimaProgressMonitor";
    private static final String CONFIG_FILE = "config.properties";

    // 定义配置项的“键”，后续我们都用这些常量来读写，避免写错字符串
    public static final String KEY_PHOTO_FOLDER_PATH = "photo.folder.path";
    public static final String KEY_BOUNDARY_DATA = "boundary.data";

    // --- 单例模式实现 ---
    private static final ConfigManager instance = new ConfigManager();
    public static ConfigManager getInstance() {
        return instance;
    }

    // --- 核心属性 ---
    private final Properties properties = new Properties(); // Java 内置的，专门用来操作 .properties 文件的类
    private final File configFile;

    /**
     * 构造方法，设为 private 以实现单例模式。
     * 在这里，我们会确定配置文件的最终存储路径。
     * 我们选择将它存放在用户的主目录下（比如 C:\Users\你的用户名\.XimaProgressMonitor\config.properties），
     * 这是一个标准的、不会引起权限问题的做法。
     */
    private ConfigManager() {
        String userHome = System.getProperty("user.home");
        File configDir = new File(userHome, CONFIG_DIR);
        if (!configDir.exists()) {
            configDir.mkdir(); // 如果文件夹不存在，就创建它
        }
        this.configFile = new File(configDir, CONFIG_FILE);
        loadProperties(); // 在管家被创建时，就尝试加载一次已有的配置
    }

    /**
     * 从文件中加载配置到内存。
     */
    public void loadProperties() {
        if (!configFile.exists()) {
            return; // 如果配置文件还不存在，就直接跳过
        }
        try (FileInputStream fis = new FileInputStream(configFile)) {
            properties.load(fis);
            System.out.println("成功加载配置文件: " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("加载配置文件时发生错误: " + e.getMessage());
        }
    }

    /**
     * 将内存中的配置保存到文件。
     */
    public void saveProperties() {
        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            properties.store(fos, "XIMA Progress Monitor Configuration");
            System.out.println("成功保存配置文件: " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("保存配置文件时发生错误: " + e.getMessage());
        }
    }

    /**
     * 获取一个配置项的值。
     * @param key 要获取的配置项的键
     * @return 配置项的值（字符串），如果不存在则返回 null
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * 获取一个配置项的值，如果不存在则返回一个默认值。
     * @param key 要获取的配置项的键
     * @param defaultValue 默认值
     * @return 配置项的值或默认值
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * 设置一个配置项的值（仅在内存中，需要调用 saveProperties() 才会写入文件）。
     * @param key 要设置的配置项的键
     * @param value 要设置的值
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }
}