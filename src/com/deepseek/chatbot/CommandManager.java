package com.deepseek.chatbot;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 指令管理器：负责解析自然语言并执行对应的操作
 */
public class CommandManager {

    // 存储指令关键词与对应执行方法的映射
    private final Map<String, Consumer<String>> commandMap;
    // 回调接口，用于将执行结果通知给界面
    private CommandExecutionListener listener;

    public interface CommandExecutionListener {
        void onCommandExecuted(String command, String result, Object... args);
    }

    public CommandManager() {
        commandMap = new HashMap<>();
        initializeCommands();
    }

    public void setListener(CommandExecutionListener listener) {
        this.listener = listener;
    }

    /**
     * 初始化所有可用的命令
     */
    private void initializeCommands() {
        // 示例命令：开关类
        commandMap.put("开灯", this::turnOnLight);
        commandMap.put("关灯", this::turnOffLight);
        commandMap.put("打开灯", this::turnOnLight);
        commandMap.put("关闭灯", this::turnOffLight);
        commandMap.put("灯打开", this::turnOnLight);
        commandMap.put("灯关闭", this::turnOffLight);
        commandMap.put("切换灯", this::toggleLight);
        commandMap.put("灯开关", this::toggleLight);

        // 示例命令：颜色控制
        commandMap.put("红色", this::changeColor);
        commandMap.put("变成红色", this::changeColor);
        commandMap.put("蓝色", this::changeColor);
        commandMap.put("变成蓝色", this::changeColor);
        commandMap.put("绿色", this::changeColor);
        commandMap.put("变成绿色", this::changeColor);
        commandMap.put("黄色", this::changeColor);
        commandMap.put("变成黄色", this::changeColor);
        commandMap.put("紫色", this::changeColor);
        commandMap.put("变成紫色", this::changeColor);
        commandMap.put("随机颜色", this::changeColor);
        commandMap.put("换一个颜色", this::changeColor);

        // 示例命令：界面控制
        commandMap.put("清屏", this::clearScreen);
        commandMap.put("切换主题", this::toggleTheme);
        commandMap.put("显示日志", this::showLogPanel);
        commandMap.put("隐藏日志", this::hideLogPanel);

        // 示例命令：应用控制
        commandMap.put("刷新", this::refreshApp);
        commandMap.put("检查更新", this::checkUpdate);
        commandMap.put("退出程序", this::exitApp);
    }

    /**
     * 核心方法：解析用户输入并尝试执行命令
     * @return 如果识别出命令并执行，返回true；否则返回false
     */
    public boolean tryExecuteCommand(String userInput) {
        String normalizedInput = userInput.toLowerCase().trim();

        for (Map.Entry<String, Consumer<String>> entry : commandMap.entrySet()) {
            if (normalizedInput.contains(entry.getKey().toLowerCase())) {
                // 找到匹配的命令，执行它
                entry.getValue().accept(userInput);
                return true;
            }
        }
        return false; // 未识别出命令
    }

    // ============== 以下是具体的命令实现方法 ==============

    private void turnOnLight(String originalCommand) {
        System.out.println("[指令] 执行开灯操作");
        if (listener != null) {
            listener.onCommandExecuted("开灯", "灯光已打开", "light_on");
        }
    }

    private void turnOffLight(String originalCommand) {
        System.out.println("[指令] 执行关灯操作");
        if (listener != null) {
            listener.onCommandExecuted("关灯", "灯光已关闭", "light_off");
        }
    }

    private void toggleLight(String originalCommand) {
        System.out.println("[指令] 切换灯光");
        if (listener != null) {
            boolean turnOn = Math.random() > 0.5;
            if (turnOn) {
                listener.onCommandExecuted("开灯", "灯光已打开", "light_on");
            } else {
                listener.onCommandExecuted("关灯", "灯光已关闭", "light_off");
            }
        }
    }

    private void changeColor(String originalCommand) {
        System.out.println("[指令] 改变颜色: " + originalCommand);
        if (listener != null) {
            String color = "random";
            if (originalCommand.contains("红")) color = "red";
            else if (originalCommand.contains("蓝")) color = "blue";
            else if (originalCommand.contains("绿")) color = "green";
            else if (originalCommand.contains("黄")) color = "yellow";
            else if (originalCommand.contains("紫")) color = "purple";

            listener.onCommandExecuted("改变颜色", "颜色已切换为" + color, color);
        }
    }

    private void clearScreen(String originalCommand) {
        System.out.println("[指令] 清屏");
        if (listener != null) {
            listener.onCommandExecuted("清屏", "屏幕已清空");
        }
    }

    private void toggleTheme(String originalCommand) {
        System.out.println("[指令] 切换主题");
        if (listener != null) {
            boolean isDark = Math.random() > 0.5;
            listener.onCommandExecuted("切换主题", "已切换主题", isDark ? "dark" : "light");
        }
    }

    private void showLogPanel(String originalCommand) {
        System.out.println("[指令] 显示日志面板");
        if (listener != null) {
            listener.onCommandExecuted("显示日志", "日志面板已显示", "log_visible");
        }
    }

    private void hideLogPanel(String originalCommand) {
        System.out.println("[指令] 隐藏日志面板");
        if (listener != null) {
            listener.onCommandExecuted("隐藏日志", "日志面板已隐藏", "log_hidden");
        }
    }

    private void refreshApp(String originalCommand) {
        System.out.println("[指令] 刷新应用");
        if (listener != null) {
            listener.onCommandExecuted("刷新", "应用已刷新");
        }
    }

    private void checkUpdate(String originalCommand) {
        System.out.println("[指令] 检查更新");
        if (listener != null) {
            boolean hasUpdate = Math.random() > 0.7;
            listener.onCommandExecuted("检查更新",
                    hasUpdate ? "发现新版本" : "当前已是最新版本",
                    hasUpdate);
        }
    }

    private void exitApp(String originalCommand) {
        System.out.println("[指令] 退出程序");
        if (listener != null) {
            listener.onCommandExecuted("退出程序", "正在退出程序");
        }
    }
}