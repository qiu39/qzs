package com.deepseek.chatbot.controller;

import com.deepseek.chatbot.AIControlBridge;
import com.deepseek.chatbot.view.MainView;
import javafx.application.Platform;

public class MainController {

    private final MainView view;
    private final AIControlBridge aiControlBridge;
    private boolean isProcessing = false;
    private boolean aiEnabled = false; // AI功能是否启用

    public MainController(MainView view) {
        this.view = view;
        // 初始化AI控制桥接器（不传密钥，稍后通过设置注入）
        this.aiControlBridge = new AIControlBridge("");

        System.out.println("=== AI智能控制系统初始化 ===");
        System.out.println("模式: 100% AI控制");
        System.out.println("当前AI状态: " + (aiEnabled ? "已启用" : "未启用（需要设置API密钥）"));

        Platform.runLater(() -> {
            setupEventHandlers();
            updateStatusLabel();
        });
    }

    /**
     * 设置API密钥（开启AI功能）
     */
    public void setAIControlApiKey(String apiKey) {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            aiControlBridge.setApiKey(apiKey);
            aiEnabled = true;
            System.out.println("AI功能已启用，密钥已设置");

            // 更新状态标签
            Platform.runLater(() -> {
                view.getStatusLabel().setText("状态: AI控制已启用");
                view.getStatusLabel().setStyle("-fx-text-fill: #27ae60;");
            });
        } else {
            aiEnabled = false;
            System.out.println("AI功能已禁用（密钥为空）");
        }
    }

    /**
     * 更新状态标签
     */
    private void updateStatusLabel() {
        if (view.getStatusLabel() != null) {
            if (aiEnabled) {
                view.getStatusLabel().setText("状态: AI智能控制已启用");
                view.getStatusLabel().setStyle("-fx-text-fill: #27ae60;");
            } else {
                view.getStatusLabel().setText("状态: 请设置API密钥以启用AI控制");
                view.getStatusLabel().setStyle("-fx-text-fill: #e74c3c;");
            }
        }
    }

    private void setupEventHandlers() {
        // 发送按钮
        view.getSendButton().setOnAction(e -> sendMessage());

        // 回车键发送
        view.getInputField().setOnAction(e -> sendMessage());

        // 清空按钮（直接清空聊天，不经过AI）
        view.getClearButton().setOnAction(e -> clearChat());

        // 帮助按钮
        view.getHelpButton().setOnAction(e -> showHelp());

        System.out.println("事件处理器已设置");
    }

    /**
     * 核心方法：发送消息给AI处理
     */
    private void sendMessage() {
        if (isProcessing) {
            appendMessage("系统", "请等待上一条消息处理完成");
            return;
        }

        String message = view.getInputField().getText().trim();
        if (message.isEmpty()) {
            return;
        }

        // 显示用户消息
        appendMessage("你", message);
        view.getInputField().clear();

        // 检查AI是否启用
        if (!aiEnabled || !aiControlBridge.hasValidKey()) {
            appendMessage("系统", "⚠️ AI功能未启用，请先在设置中配置API密钥");
            return;
        }

        // 显示处理进度
        showProgress(true);

        // 在新线程中调用AI
        new Thread(() -> {
            isProcessing = true;
            System.out.println("正在向AI发送指令: \"" + message + "\"");

            try {
                // 100%依赖AI处理
                AIControlBridge.AIControlResult aiResult = aiControlBridge.processUserCommand(message);

                Platform.runLater(() -> {
                    // 显示AI的文本回复
                    appendMessage("DeepSeek", aiResult.getAiReply());

                    // 执行AI解析出的指令
                    if (aiResult.hasCommand()) {
                        executeAICommand(aiResult);
                    }

                    // 隐藏进度指示器
                    showProgress(false);
                });

            } catch (Exception e) {
                System.err.println("AI处理异常: " + e.getMessage());
                e.printStackTrace();

                Platform.runLater(() -> {
                    appendMessage("系统", "❌ AI处理失败: " + e.getMessage());
                    showProgress(false);
                });
            } finally {
                isProcessing = false;
                System.out.println("AI处理完成");
            }
        }).start();
    }

    /**
     * 执行AI返回的JSON指令
     */
    private void executeAICommand(AIControlBridge.AIControlResult result) {
        String command = result.getCommand();
        String param = result.getParameter();

        System.out.println("执行AI指令: " + command + ", 参数: " + param);

        try {
            switch (command) {
                case "changeColorBlock":
                    view.changeColorBlock(param);
                    appendMessage("系统", "✅ 颜色已变为: " + param);
                    break;

                case "controlLight":
                    boolean turnOn = false;
                    if ("true".equalsIgnoreCase(param) || "开".equals(param) || "打开".equals(param)) {
                        turnOn = true;
                    }
                    view.controlLight(turnOn);
                    appendMessage("系统", "✅ 灯光已" + (turnOn ? "打开" : "关闭"));
                    break;

                case "multiCommand":
                    // 更灵活地处理参数格式
                    String cleanParam = param;
                    if (cleanParam.startsWith("[")) cleanParam = cleanParam.substring(1);
                    if (cleanParam.endsWith("]")) cleanParam = cleanParam.substring(0, cleanParam.length() - 1);
                    cleanParam = cleanParam.replace("\"", "").trim();

                    if (!cleanParam.isEmpty()) {
                        String[] commands = cleanParam.split(",");
                        for (String cmd : commands) {
                            String[] parts = cmd.split(":");
                            if (parts.length == 2) {
                                executeSingleCommand(parts[0].trim(), parts[1].trim());
                            }
                        }
                        appendMessage("系统", "✅ 复合指令执行完成");
                    }
                    break;

                case "error":
                    appendMessage("系统", "❌ AI指令解析错误");
                    break;

                default:
                    // 不做操作，仅显示AI回复
                    break;
            }
        } catch (Exception e) {
            System.err.println("执行指令时出错: " + e.getMessage());
            appendMessage("系统", "❌ 执行指令时出错: " + e.getMessage());
        }
    }

    /**
     * 执行单个指令
     */
    private void executeSingleCommand(String cmd, String param) {
        switch (cmd) {
            case "changeColorBlock":
                view.changeColorBlock(param);
                break;
            case "controlLight":
                view.controlLight(Boolean.parseBoolean(param));
                break;
        }
    }

    /**
     * 向聊天区域追加消息
     */
    private void appendMessage(String sender, String message) {
        StringBuilder formatted = new StringBuilder();
        formatted.append("========================================\n");
        formatted.append(sender).append(":\n");
        formatted.append(message).append("\n\n");

        Platform.runLater(() -> {
            view.getChatArea().appendText(formatted.toString());
            // 滚动到底部
            view.getChatArea().setScrollTop(Double.MAX_VALUE);
        });
    }

    /**
     * 清空聊天区域
     */
    private void clearChat() {
        Platform.runLater(() -> {
            view.getChatArea().clear();
            showWelcomeMessage();
        });
    }

    /**
     * 显示欢迎信息
     */
    public void showWelcomeMessage() {
        String welcome =
                "🤖 DeepSeek AI 智能控制系统\n" +
                        "========================================\n\n" +
                        "🎯 系统模式: 100% AI控制\n" +
                        "所有指令都将由DeepSeek AI解析并执行\n\n" +
                        "💡 如何使用:\n" +
                        "1. 首先点击\"设置\"按钮配置API密钥\n" +
                        "2. 然后可以用自然语言控制右侧的视觉元素\n" +
                        "3. 也可以与AI进行普通对话\n\n" +
                        "✨ 示例指令:\n" +
                        "• \"把方块变成红色\"\n" +
                        "• \"开灯并且让方块变成蓝色\"\n" +
                        "• \"关灯，然后随机换个颜色\"\n" +
                        "• \"今天的天气怎么样？\"\n\n" +
                        "现在，请开始体验AI智能控制吧！";

        appendMessage("系统", welcome);
    }

    /**
     * 显示帮助信息
     */
    private void showHelp() {
        String help =
                "📖 DeepSeek AI 智能控制 - 帮助手册\n" +
                        "========================================\n\n" +
                        "🌟 系统特点:\n" +
                        "• 100% AI控制：所有指令都由DeepSeek AI解析\n" +
                        "• 自然语言：无需记忆特定命令，用日常语言表达\n" +
                        "• 智能理解：AI能理解上下文和模糊指令\n\n" +
                        "🎨 视觉控制:\n" +
                        "• 颜色方块：可以改变颜色（红、蓝、绿、黄、紫、随机）\n" +
                        "• 灯泡：可以控制开关状态\n\n" +
                        "🗣️ 指令示例:\n" +
                        "1. 简单指令:\n" +
                        "   \"把方块变成绿色\"\n" +
                        "   \"请开灯\"\n" +
                        "   \"关灯\"\n\n" +
                        "2. 复合指令:\n" +
                        "   \"开灯并且把方块变成蓝色\"\n" +
                        "   \"先关灯，然后随机换个颜色\"\n" +
                        "   \"让方块变成暖色调\"\n\n" +
                        "3. 对话:\n" +
                        "   \"你好！\"\n" +
                        "   \"你能做什么？\"\n" +
                        "   \"解释一下什么是人工智能\"\n\n" +
                        "⚙️ 技术支持:\n" +
                        "• 需要有效的DeepSeek API密钥\n" +
                        "• 确保网络连接正常\n" +
                        "• 如有问题，请检查API密钥余额和权限";

        appendMessage("帮助系统", help);
    }

    /**
     * 显示/隐藏进度指示器
     */
    private void showProgress(boolean show) {
        Platform.runLater(() -> {
            view.getProgressIndicator().setVisible(show);
            view.getSendButton().setDisable(show);
        });
    }
}