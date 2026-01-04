package com.deepseek.chatbot;

import com.deepseek.chatbot.controller.MainController;
import com.deepseek.chatbot.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            MainView mainView = new MainView();
            MainController controller = new MainController(mainView);

            // 🔑 设置API密钥（替换为你的真实密钥）
            controller.setAIControlApiKey("sk-2cdbad685c6d41fea74bec12c237d468");

            Scene scene = new Scene(mainView.createView(), 900, 600);
            primaryStage.setTitle("DeepSeek AI智能控制系统");
            primaryStage.setScene(scene);
            primaryStage.show();

            controller.showWelcomeMessage();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}