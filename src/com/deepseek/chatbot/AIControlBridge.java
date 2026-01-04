package com.deepseek.chatbot;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import okhttp3.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AIControlBridge {
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private String apiKey;
    private final OkHttpClient httpClient;
    private final Gson gson;
    private final List<JsonObject> conversationHistory;

    // 系统提示词 (Java 8兼容格式)
    private static final String SYSTEM_PROMPT =
            "你是一个JSON指令生成器。用户的所有请求，你必须且只能返回一个严格符合以下格式的JSON对象：\n" +
                    "{\n" +
                    "  \"指令\": \"指令类型\",\n" +
                    "  \"参数\": \"参数值\",\n" +
                    "  \"回复\": \"给用户的友好回复\"\n" +
                    "}\n" +
                    "\n" +
                    "指令类型必须是以下之一：\n" +
                    "1. \"changeColorBlock\" - 改变颜色方块，参数是颜色名：\"red\", \"blue\", \"green\", \"yellow\", \"purple\", \"random\"\n" +
                    "2. \"controlLight\" - 控制灯泡，参数是 \"true\" 或 \"false\"\n" +
                    "3. \"clearChat\" - 清空聊天，参数为空字符串 \"\"\n" +
                    "4. \"multiCommand\" - 复合指令，参数是数组，如 [\"controlLight:true\", \"changeColorBlock:blue\"]\n" +
                    "5. \"none\" - 无指令（当只是普通对话时），参数为空字符串 \"\"\n" +
                    "\n" +
                    "重要规则：\n" +
                    "1. 必须返回纯JSON，不要包含任何额外的解释、说明或markdown标记\n" +
                    "2. JSON必须是有效的，可以直接被JSON解析器读取\n" +
                    "3. 如果用户请求包含多个操作，使用 \"multiCommand\" 指令类型\n" +
                    "\n" +
                    "用户输入与你的响应示例：\n" +
                    "用户：\"开灯并让方块变蓝\"\n" +
                    "你：{\"指令\":\"multiCommand\",\"参数\":[\"controlLight:true\",\"changeColorBlock:blue\"],\"回复\":\"已为您打开灯光并将方块变为蓝色\"}\n" +
                    "\n" +
                    "用户：\"关灯\"\n" +
                    "你：{\"指令\":\"controlLight\",\"参数\":\"false\",\"回复\":\"好的，灯光已关闭\"}\n" +
                    "\n" +
                    "用户：\"把方块变成红色\"\n" +
                    "你：{\"指令\":\"changeColorBlock\",\"参数\":\"red\",\"回复\":\"已为您将方块变为红色\"}\n" +
                    "\n" +
                    "用户：\"你好\"\n" +
                    "你：{\"指令\":\"none\",\"参数\":\"\",\"回复\":\"你好！我是您的AI助手，可以帮您控制视觉元素或回答其他问题\"}\n" +
                    "\n" +
                    "现在，请严格按照上述格式响应用户的请求。只返回JSON对象，不要有其他内容。";

    public AIControlBridge(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
        this.conversationHistory = new ArrayList<>();
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", SYSTEM_PROMPT);
        conversationHistory.add(systemMsg);
    }

    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public boolean hasValidKey() { return apiKey != null && !apiKey.trim().isEmpty(); }

    public AIControlResult processUserCommand(String userMessage) {
        if (!hasValidKey()) {
            return new AIControlResult("error", "", "API密钥未设置");
        }
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        conversationHistory.add(userMsg);

        try {
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", "deepseek-chat");
            requestBody.addProperty("temperature", 0.3);
            requestBody.addProperty("max_tokens", 500);
            requestBody.add("messages", gson.toJsonTree(conversationHistory));

            RequestBody body = RequestBody.create(
                    gson.toJson(requestBody),
                    MediaType.parse("application/json; charset=utf-8")
            );
            Request request = new Request.Builder()
                    .url(API_URL)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    conversationHistory.remove(conversationHistory.size() - 1);
                    return new AIControlResult("error", "", "API请求失败: " + response.code());
                }
                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                String aiReply = jsonResponse.getAsJsonArray("choices")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("message")
                        .get("content").getAsString();

                JsonObject assistantMsg = new JsonObject();
                assistantMsg.addProperty("role", "assistant");
                assistantMsg.addProperty("content", aiReply);
                conversationHistory.add(assistantMsg);

                return parseAIResponse(aiReply);
            }
        } catch (IOException e) {
            conversationHistory.remove(conversationHistory.size() - 1);
            return new AIControlResult("error", "", "网络错误");
        } catch (Exception e) {
            conversationHistory.remove(conversationHistory.size() - 1);
            return new AIControlResult("error", "", "解析错误");
        }
    }

    private AIControlResult parseAIResponse(String aiReply) {
        System.out.println("=== AI原始回复 ===");
        System.out.println(aiReply);
        System.out.println("===================");

        try {
            String jsonStr = aiReply.trim();

            // 尝试从AI回复中提取JSON（处理多种可能格式）
            // 移除可能的markdown代码块标记
            if (jsonStr.startsWith("```json")) {
                jsonStr = jsonStr.substring(7, jsonStr.length() - 3).trim();
            } else if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.substring(3, jsonStr.length() - 3).trim();
            }

            System.out.println("提取后的JSON字符串: " + jsonStr);

            // 尝试解析JSON
            JsonObject json = gson.fromJson(jsonStr, JsonObject.class);
            String command = json.get("指令").getAsString();
            String parameter = json.get("参数").getAsString();
            String reply = json.get("回复").getAsString();

            System.out.println("解析成功 - 指令: " + command + ", 参数: " + parameter);

            return new AIControlResult(command, parameter, reply);

        } catch (JsonSyntaxException e) {
            System.out.println("JSON解析失败，AI返回的不是有效JSON格式");
            System.out.println("错误信息: " + e.getMessage());
            // 如果AI没有返回有效JSON，当作普通对话处理
            return new AIControlResult("none", "", aiReply);
        } catch (Exception e) {
            System.out.println("解析过程中出现其他错误: " + e.getMessage());
            return new AIControlResult("error", "", "指令格式错误: " + e.getMessage());
        }
    }

    public void clearHistory() {
        if (!conversationHistory.isEmpty()) {
            JsonObject systemMsg = conversationHistory.get(0);
            conversationHistory.clear();
            conversationHistory.add(systemMsg);
        }
    }

    public static class AIControlResult {
        private final String command;
        private final String parameter;
        private final String aiReply;
        public AIControlResult(String command, String parameter, String aiReply) {
            this.command = command; this.parameter = parameter; this.aiReply = aiReply;
        }
        public String getCommand() { return command; }
        public String getParameter() { return parameter; }
        public String getAiReply() { return aiReply; }
        public boolean hasCommand() { return !"none".equals(command) && !"error".equals(command); }
    }
}