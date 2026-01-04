package com.deepseek.chatbot.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.DropShadow;
import javafx.application.Platform;

public class MainView {

    private TextArea chatArea;
    private TextField inputField;
    private Button sendButton;
    private Button clearButton;
    private Button helpButton;
    private ProgressIndicator progressIndicator;
    private Label statusLabel;
    private VBox rightPanel;
    private Rectangle colorBlock;
    private Circle lightBulb;
    private boolean isLightOn = false;
    private final DropShadow bulbGlow;

    public MainView() {
        // 初始化灯泡光晕效果
        bulbGlow = new DropShadow();
        bulbGlow.setColor(Color.rgb(255, 255, 150, 0.7));
        bulbGlow.setWidth(50);
        bulbGlow.setHeight(50);
        bulbGlow.setRadius(25);
        bulbGlow.setSpread(0.3);
    }

    public BorderPane createView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // 1. 创建顶部标题栏
        VBox topBar = createTopBar();
        root.setTop(topBar);

        // 2. 创建中央聊天区域
        VBox chatBox = createChatArea();
        root.setCenter(chatBox);

        // 3. 创建底部输入区域
        HBox inputBox = createInputArea();
        root.setBottom(inputBox);

        // 4. 新增：右侧状态面板
        rightPanel = createRightPanel();
        root.setRight(rightPanel);

        return root;
    }

    private VBox createTopBar() {
        VBox topBar = new VBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER);
        topBar.setStyle("-fx-background-color: #2c3e50; -fx-background-radius: 10;");

        Label titleLabel = new Label("DeepSeek 智能对话机器人");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label statusLabel = new Label("状态: 已连接");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #ecf0f1;");

        topBar.getChildren().addAll(titleLabel, statusLabel);
        return topBar;
    }

    private VBox createChatArea() {
        VBox chatBox = new VBox(10);
        chatBox.setPadding(new Insets(10));
        chatBox.setAlignment(Pos.TOP_CENTER);

        // 聊天显示区域
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setStyle("-fx-font-size: 14px; " +
                "-fx-background-color: white; " +
                "-fx-border-color: #bdc3c7; " +
                "-fx-border-radius: 5; " +
                "-fx-padding: 10;");
        chatArea.setPrefHeight(400);

        ScrollPane scrollPane = new ScrollPane(chatArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; " +
                "-fx-border-color: transparent;");
        scrollPane.setPrefHeight(420);

        // 进度指示器
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(30, 30);

        HBox progressBox = new HBox(progressIndicator);
        progressBox.setAlignment(Pos.CENTER);

        chatBox.getChildren().addAll(scrollPane, progressBox);
        return chatBox;
    }

    private HBox createInputArea() {
        HBox inputBox = new HBox(10);
        inputBox.setPadding(new Insets(10, 0, 0, 0));
        inputBox.setAlignment(Pos.CENTER);

        inputField = new TextField();
        inputField.setPromptText("请输入您的问题或命令...");
        inputField.setStyle("-fx-font-size: 14px; " +
                "-fx-padding: 10; " +
                "-fx-background-radius: 20; " +
                "-fx-border-radius: 20;");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        sendButton = createStyledButton("发送", "#3498db");
        sendButton.setPrefWidth(80);

        clearButton = createStyledButton("清空", "#e74c3c");
        clearButton.setPrefWidth(80);

        helpButton = createStyledButton("帮助", "#2ecc71");
        helpButton.setPrefWidth(80);

        inputBox.getChildren().addAll(inputField, sendButton, clearButton, helpButton);
        return inputBox;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20, 15, 20, 15));
        panel.setPrefWidth(250);
        panel.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 0 1;");

        // 面板标题
        Label panelTitle = new Label("🤖 AI控制面板");
        panelTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // 状态显示
        Label statusTitle = new Label("系统状态:");
        statusTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        statusLabel = new Label("AI控制未启用");
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-style: italic;"); // 红色表示未启用

        // 可用指令列表 - 更新为AI控制说明
        Label commandsTitle = new Label("AI控制说明:");
        commandsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        TextArea commandsList = new TextArea();
        commandsList.setEditable(false);
        commandsList.setWrapText(true);
        commandsList.setPrefHeight(150);
        commandsList.setText(String.join("\n",
                "🌟 100% AI智能控制",
                "所有指令由DeepSeek AI解析",
                "",
                "✨ 示例指令:",
                "• \"把方块变成红色\"",
                "• \"开灯并让方块变蓝\"",
                "• \"关灯，随机换个颜色\"",
                "• \"今天的天气怎么样？\"",
                "",
                "⚙️ 使用前请先设置",
                "API密钥以启用AI功能"
        ));
        commandsList.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e9ecef;");

        // 颜色方块演示
        Label colorTitle = new Label("🎨 颜色方块:");
        colorTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        colorBlock = new Rectangle(100, 60);
        colorBlock.setArcWidth(10);
        colorBlock.setArcHeight(10);
        colorBlock.setFill(Color.rgb(52, 152, 219));
        colorBlock.setStroke(Color.rgb(41, 128, 185));
        colorBlock.setStrokeWidth(2);

        HBox colorBox = new HBox(colorBlock);
        colorBox.setAlignment(Pos.CENTER);

        // 灯泡演示
        Label lightTitle = new Label("💡 灯泡状态:");
        lightTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        lightBulb = new Circle(30);
        lightBulb.setFill(Color.rgb(149, 165, 166));
        lightBulb.setStroke(Color.rgb(127, 140, 141));
        lightBulb.setStrokeWidth(2);

        HBox lightBox = new HBox(lightBulb);
        lightBox.setAlignment(Pos.CENTER);

        panel.getChildren().addAll(
                panelTitle, new Separator(),
                statusTitle, statusLabel, new Separator(),
                commandsTitle, commandsList, new Separator(),
                colorTitle, colorBox, new Separator(),
                lightTitle, lightBox
        );

        return panel;
    }

    // ========== 新增的视觉控制方法 ==========

    /**
     * 改变颜色方块的颜色
     */
    public void changeColorBlock(String colorName) {
        Platform.runLater(() -> {
            Color newColor;

            switch (colorName.toLowerCase()) {
                case "red":
                    newColor = Color.rgb(231, 76, 60);
                    break;
                case "blue":
                    newColor = Color.rgb(52, 152, 219);
                    break;
                case "green":
                    newColor = Color.rgb(46, 204, 113);
                    break;
                case "yellow":
                    newColor = Color.rgb(241, 196, 15);
                    break;
                case "purple":
                    newColor = Color.rgb(155, 89, 182);
                    break;
                case "random":
                default:
                    newColor = Color.rgb(
                            (int)(Math.random() * 200) + 55,
                            (int)(Math.random() * 200) + 55,
                            (int)(Math.random() * 200) + 55
                    );
                    break;
            }

            colorBlock.setFill(newColor);
            Color strokeColor = newColor.darker();
            colorBlock.setStroke(strokeColor);
            statusLabel.setText("颜色已切换: " + colorName);
        });
    }

    /**
     * 控制灯泡状态
     */
    public void controlLight(boolean turnOn) {
        Platform.runLater(() -> {
            isLightOn = turnOn;
            if (turnOn) {
                lightBulb.setFill(Color.rgb(255, 255, 150));
                lightBulb.setEffect(bulbGlow);
                lightBulb.setStroke(Color.rgb(255, 255, 100));
                statusLabel.setText("灯泡: 已打开");
            } else {
                lightBulb.setFill(Color.rgb(149, 165, 166));
                lightBulb.setEffect(null);
                lightBulb.setStroke(Color.rgb(127, 140, 141));
                statusLabel.setText("灯泡: 已关闭");
            }
        });
    }

    /**
     * 切换灯泡状态
     */
    public void toggleLight() {
        controlLight(!isLightOn);
    }

    // ========== 原有的Getter方法 ==========

    public TextArea getChatArea() { return chatArea; }
    public TextField getInputField() { return inputField; }
    public Button getSendButton() { return sendButton; }
    public Button getClearButton() { return clearButton; }
    public Button getHelpButton() { return helpButton; }
    public ProgressIndicator getProgressIndicator() { return progressIndicator; }
    public Label getStatusLabel() { return statusLabel; }
    public boolean isLightOn() { return isLightOn; }

    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-text-fill: white; " +
                "-fx-background-color: " + color + "; " +
                "-fx-background-radius: 20; " +
                "-fx-padding: 10 20; " +
                "-fx-cursor: hand;");

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-font-size: 14px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-color: " + darkenColor(color) + "; " +
                        "-fx-background-radius: 20; " +
                        "-fx-padding: 10 20; " +
                        "-fx-cursor: hand;"));

        button.setOnMouseExited(e ->
                button.setStyle("-fx-font-size: 14px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-color: " + color + "; " +
                        "-fx-background-radius: 20; " +
                        "-fx-padding: 10 20; " +
                        "-fx-cursor: hand;"));

        return button;
    }

    private String darkenColor(String color) {
        if (color.equals("#3498db")) return "#2980b9";
        if (color.equals("#e74c3c")) return "#c0392b";
        if (color.equals("#2ecc71")) return "#27ae60";
        return color;
    }
}