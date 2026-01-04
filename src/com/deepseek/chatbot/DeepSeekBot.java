package com.deepseek.chatbot;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DeepSeekBot {
    // 改为非final成员变量，允许通过setter修改
    private String apiKey;
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";

    private final OkHttpClient httpClient;
    private final Gson gson;
    private final List<Message> conversationHistory;

    // 构造函数：可以初始化时传入API密钥，也可以后续设置
//    public DeepSeekBot() {
//        this(null); // 初始化为null，稍后通过setApiKey设置
//    }
    public DeepSeekBot() {
        // 将 null 替换为你的真实API密钥（带引号）
        this("sk-2cdbad685c6d41fea74bec12c237d468");
        System.out.println("测试：使用硬编码API密钥初始化。");
    }

    public DeepSeekBot(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
        this.conversationHistory = new ArrayList<>();
    }

    /**
     * 核心方法：向DeepSeek API发送请求并获取回复
     */
    public String getResponse(String userInput) {
        // 1. 检查API密钥是否已设置
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "错误：请先在设置中配置API密钥。";
        }

        // 2. 将用户输入加入历史
        conversationHistory.add(new Message("user", userInput));

        try {
            // 3. 构建请求JSON体
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", "deepseek-chat");
            requestBody.addProperty("stream", false);
            requestBody.add("messages", gson.toJsonTree(conversationHistory));
            requestBody.addProperty("temperature", 0.7);
            requestBody.addProperty("max_tokens", 2000);

            RequestBody body = RequestBody.create(
                    gson.toJson(requestBody),
                    MediaType.parse("application/json; charset=utf-8")
            );

            // 4. 构建HTTP请求
            Request request = new Request.Builder()
                    .url(API_URL)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .build();

            // 5. 发送请求并获取响应
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorMsg = handleError(response.code(), response.body().string());
                    conversationHistory.remove(conversationHistory.size() - 1);
                    return "API请求失败: " + errorMsg;
                }

                // 6. 解析响应
                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

                String aiReply = jsonResponse.getAsJsonArray("choices")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("message")
                        .get("content").getAsString();

                // 7. 将AI回复加入历史
                conversationHistory.add(new Message("assistant", aiReply));

                // 8. 限制历史记录长度（保持最近10轮对话）
                if (conversationHistory.size() > 20) {
                    conversationHistory.subList(0, conversationHistory.size() - 10);
                }

                return aiReply;
            }

        } catch (IOException e) {
            e.printStackTrace();
            conversationHistory.remove(conversationHistory.size() - 1);
            return "网络请求出错，请检查网络连接: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            conversationHistory.remove(conversationHistory.size() - 1);
            return "处理响应时发生错误: " + e.getMessage();
        }
    }

    /**
     * 设置API密钥的方法（MainController会调用此方法）
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
        System.out.println("DeepSeekBot: API密钥已" + (apiKey != null && !apiKey.trim().isEmpty() ? "设置" : "清除"));
    }

    /**
     * 获取当前API密钥状态（用于调试）
     */
    public String getApiKeyStatus() {
        if (apiKey == null) return "未设置";
        if (apiKey.trim().isEmpty()) return "已设置为空";
        return "已设置（" + apiKey.substring(0, Math.min(5, apiKey.length())) + "***）";
    }

    /**
     * 清空对话历史
     */
    public void clearConversationHistory() {
        conversationHistory.clear();
        System.out.println("DeepSeekBot: 对话历史已清空");
    }

    /**
     * 错误处理方法
     */
    private String handleError(int code, String body) {
        switch (code) {
            case 401: return "API密钥无效或过期";
            case 429: return "请求频率超限，请稍后再试";
            case 400: return "请求参数错误";
            case 403: return "权限不足，请检查API密钥";
            case 404: return "API端点不存在，请检查URL";
            case 500: return "服务器内部错误";
            case 502:
            case 503:
            case 504: return "服务器暂时不可用，请稍后重试";
            default: return "HTTP错误 " + code + ": " + body;
        }
    }

    /**
     * 内部消息类
     */
    private static class Message {
        String role;
        String content;

        Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}