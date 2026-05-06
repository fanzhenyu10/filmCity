package com.example.filmcity.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/chat")
public class ChatController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 智谱AI API配置
    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String ZHIPU_API_KEY = "82159b4724314728a1de3e0d0cfeb862.9fQ1o9JFlCBpNXU5";

    // 主AI接口 - 调用智谱AI
    @PostMapping("/ai")
    public ResponseEntity<Map<String, Object>> aiChat(@RequestBody Map<String, String> requestBody) {

        System.out.println("=== 收到AI聊天请求 ===");
        System.out.println("请求数据: " + requestBody);

        String userMessage = requestBody.get("message");

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return buildErrorResponse("400", "消息不能为空");
        }

        try {
            // 调用智谱AI
            String aiReply = callZhiPuAI(userMessage);
            if (aiReply != null && !aiReply.isEmpty()) {
                System.out.println("智谱AI回复成功，长度: " + aiReply.length());
                return buildSuccessResponse(aiReply);
            }

            // 如果智谱AI失败，使用本地回复
            System.out.println("智谱AI调用失败，使用本地回复");
            return simpleChat(requestBody);

        } catch (Exception e) {
            System.err.println("AI服务调用出错: " + e.getMessage());
            e.printStackTrace();
            return buildErrorResponse("500", "AI服务异常: " + e.getMessage());
        }
    }

    // 调用智谱AI API
    private String callZhiPuAI(String userMessage) {
        try {
            System.out.println("正在调用智谱AI API...");

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + ZHIPU_API_KEY);

            // 构建请求体
            Map<String, Object> request = new HashMap<>();
            request.put("model", "glm-4-flash");

            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();

            // 系统提示词
            messages.add(Map.of(
                    "role", "system",
                    "content", "你是一个专业的客服助手，专门回答用户关于产品、服务、价格、电影推荐等问题。"
                            + "请保持回答简洁、友好、有帮助。用中文回复，保持积极热情的语气。"
            ));

            // 用户消息
            messages.add(Map.of("role", "user", "content", userMessage));

            request.put("messages", messages);
            request.put("max_tokens", 1000);
            request.put("temperature", 0.7);
            request.put("stream", false);

            // 发送请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(ZHIPU_API_URL, entity, String.class);

            System.out.println("智谱AI响应状态: " + response.getStatusCode());

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // 解析响应
                Map<String, Object> responseMap = objectMapper.readValue(response.getBody(), Map.class);

                // 智谱AI v4 API的响应格式通常是:
                // {
                //   "choices": [
                //     {
                //       "message": {
                //         "content": "回复内容"
                //       }
                //     }
                //   ]
                // }

                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
                    if (message != null) {
                        String content = (String) message.get("content");
                        if (content != null && !content.trim().isEmpty()) {
                            return content.trim();
                        }
                    }
                }

                System.err.println("无法解析智谱AI响应: " + responseMap);

            } else {
                System.err.println("智谱AI请求失败，状态码: " + response.getStatusCode());
                System.err.println("响应体: " + response.getBody());
            }

        } catch (Exception e) {
            System.err.println("智谱AI调用异常: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // 本地回复（降级方案）
    @PostMapping("/simple")
    public ResponseEntity<Map<String, Object>> simpleChat(@RequestBody Map<String, String> requestBody) {

        System.out.println("=== 使用本地回复 ===");

        String userMessage = requestBody.get("message");

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return buildErrorResponse("400", "消息不能为空");
        }

        // 本地智能回复
        String reply = generateLocalReply(userMessage);
        System.out.println("本地回复: " + reply);
        return buildSuccessResponse(reply);
    }

    // 生成本地回复
    private String generateLocalReply(String userMessage) {
        String lowerMsg = userMessage.toLowerCase();
        Random random = new Random();

        if (lowerMsg.contains("你好") || lowerMsg.contains("hello") || lowerMsg.contains("hi")) {
            return "您好！我是AI智能客服，智谱AI服务暂时不可用。\n请问有什么可以帮您？";
        } else if (lowerMsg.contains("价格") || lowerMsg.contains("多少钱")) {
            return "💰 产品价格：\n- 基础版：99元/月\n- 专业版：299元/月\n- 企业版：899元/月\n\n🎁 新用户首月1元体验！";
        } else if (lowerMsg.contains("电影") || lowerMsg.contains("film")) {
            return "🎬 热门电影推荐：\n1. 《热辣滚烫》评分9.1\n2. 《飞驰人生2》评分8.8\n3. 《第二十条》评分9.0\n\n所有影片正在热映中！";
        } else if (lowerMsg.contains("时间") || lowerMsg.contains("营业")) {
            return "⏰ 服务时间：\n- AI客服：24小时在线\n- 人工客服：9:00-21:00\n- 技术支持：周一至周五 9:00-18:00";
        } else if (lowerMsg.contains("联系") || lowerMsg.contains("电话")) {
            return "📞 联系方式：\n- 客服热线：400-123-4567\n- 邮箱：support@example.com\n- 微信：ExampleService";
        } else if (lowerMsg.contains("功能") || lowerMsg.contains("能做什么")) {
            return "✨ 主要功能：\n1. 智能问答\n2. 价格咨询\n3. 电影推荐\n4. 技术支持\n5. 联系方式查询";
        } else if (lowerMsg.contains("谢谢") || lowerMsg.contains("感谢")) {
            return "不客气！很高兴能帮助您！😊";
        } else {
            return "收到您的问题：「" + userMessage + "」\n\nAI服务暂时不可用，我会尽快为您处理这个问题。";
        }
    }

    // 测试接口
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> test() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", "200");
        response.put("message", "后端服务正常");
        response.put("data", Map.of("status", "running"));
        return ResponseEntity.ok(response);
    }

    // 测试智谱AI连接
    @PostMapping("/test-zhipu")
    public ResponseEntity<Map<String, Object>> testZhiPuConnection() {
        try {
            String testReply = callZhiPuAI("你好，请简单介绍一下你自己");

            if (testReply != null && !testReply.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("code", "200");
                response.put("message", "智谱AI连接成功");
                response.put("data", Map.of(
                        "reply", testReply.substring(0, Math.min(200, testReply.length())),
                        "status", "connected"
                ));
                return ResponseEntity.ok(response);
            } else {
                return buildErrorResponse("503", "智谱AI连接失败，请检查API Key");
            }

        } catch (Exception e) {
            return buildErrorResponse("500", "测试异常: " + e.getMessage());
        }
    }

    // 构建成功响应
    private ResponseEntity<Map<String, Object>> buildSuccessResponse(String reply) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", "200");
        response.put("message", "success");
        response.put("data", Map.of("reply", reply));
        return ResponseEntity.ok(response);
    }

    // 构建错误响应
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", null);
        return ResponseEntity.badRequest().body(response);
    }
}