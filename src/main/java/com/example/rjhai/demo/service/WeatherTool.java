package com.example.rjhai.demo.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class WeatherTool {

    // @Tool 告诉 AI：这个方法可以调用
    @Tool(description = "查询指定城市的天气情况")
    public String getWeather(String city) {
        // 这里模拟返回真实数据，实际可以调第三方 API
        return "今天 " + city + " 天气晴朗，气温 25°C，适合出门玩";
    }

    @Tool(description = "计算两个数字的和")
    public int add(int a, int b) {
        return a + b;
    }
}
