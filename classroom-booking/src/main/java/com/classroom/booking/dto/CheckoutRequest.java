package com.classroom.booking.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class CheckoutRequest {
    private String deviceFeedback;

    /**
     * 前端发送结构化反馈 {lighting, sanitation, deviceOk, comment}
     * 自动收集为 JSON 字符串存入 deviceFeedback
     */
    private Map<String, Object> feedbackParts = new LinkedHashMap<>();

    @JsonAnySetter
    public void set(String key, Object value) {
        // 匹配前端字段: lighting, sanitation, deviceOk, comment
        if ("lighting".equals(key) || "sanitation".equals(key)
                || "deviceOk".equals(key) || "comment".equals(key)) {
            feedbackParts.put(key, value);
            this.deviceFeedback = feedbackParts.toString();
        } else if ("deviceFeedback".equals(key) && value instanceof String s) {
            this.deviceFeedback = s;
        }
    }
}
