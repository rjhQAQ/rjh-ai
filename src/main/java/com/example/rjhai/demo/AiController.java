package com.example.rjhai.demo;

import com.example.rjhai.demo.model.TravelPlan;
import com.example.rjhai.demo.service.WeatherTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final ChatClient chatClient;
    private final WeatherTool weatherTool;


    public AiController(ChatClient.Builder chatClientBuilder, WeatherTool weatherTool) {
        this.chatClient = chatClientBuilder.build();
        this.weatherTool = weatherTool;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    // 流式调用（新增）
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(value = "msg", defaultValue = "讲个笑话") String message) {
        return chatClient.prompt()
                .user(message)
                .stream()  // 注意这里是 stream() 而不是 call()
                .content();
    }

    @GetMapping("/template")
    public String TemplateChat(@RequestParam String name, @RequestParam String city) {

        // 1. 定义模板，用 {变量名} 占位
        String templateText = """
        你是一个专业的房产中介。
        请向 {name} 推荐一套位于 {city} 的房子，要求语气热情，不超过50字。
        """;

        // 2. 创建模板对象
        PromptTemplate template = new PromptTemplate(templateText);

        // 3. 填入变量
        var prompt = template.create(Map.of("name", name, "city", city));

        // 4. 调用模型
        return chatClient.prompt(prompt)
                .call()
                .content();
    }

    @GetMapping("/json")
    public TravelPlan jsonChat(@RequestParam String city) {

        // 1. 创建转换器，告诉 AI：我要 TravelPlan 这种格式
        BeanOutputConverter<TravelPlan> converter = new BeanOutputConverter<>(TravelPlan.class);

        // 2. 定义提示词，{format} 会自动替换成格式说明
        String templateText = """
        请为去 {city} 旅行制定一个计划。
        必须包含：目的地、天数、景点列表、预算。
        {format}
        """;

        PromptTemplate template = new PromptTemplate(templateText);

        // 3. 填入变量（city 和 format）
        var prompt = template.create(Map.of("city", city, "format", converter.getFormat()));

        // 4. 调用模型，并指定输出转换器
        return chatClient.prompt(prompt)
                .call()
                .entity(TravelPlan.class); // 关键：直接转成对象
    }

    @GetMapping("/tool")
    public String toolChat(@RequestParam String message) {

        // 1. 创建工具回调提供者
        ToolCallbackProvider tools = MethodToolCallbackProvider.builder()
                .toolObjects(weatherTool)  // 注册你的工具类
                .build();

        // 2. 调用时带上工具
        return chatClient.prompt()
                .user(message)
                .tools(tools)  // 关键：告诉 AI 可以用这些工具
                .call()
                .content();
    }

}
