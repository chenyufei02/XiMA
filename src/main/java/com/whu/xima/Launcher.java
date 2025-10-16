package com.whu.xima;

/**
 * 这是一个独立的启动器类，专门用于在 IntelliJ IDEA 中直接运行。
 * 【工作原理】
 * IDEA 的默认运行器不认识继承了 Application 的类（比如我们的 App.java），
 * 但是它认识一个标准的、包含 public static void main(String[] args) 方法的普通类。故创建这个 Launcher 类，它本身是一个普通类。
 * 当点击运行它时，它内部的 main 方法会去调用我们真正的 App 类的 main 方法。
 * App.main() 方法会启动 JavaFX 程序，而此时所有需要的 JavaFX 模块都已经在 Maven 的帮助下准备好了。这就完美地绕过了 IDEA 的限制。
 */
public class Launcher {
    public static void main(String[] args) {
        // 调用我们真正的 JavaFX 应用程序的 main 方法
        App.main(args);
    }
}