package com.eviltoxin.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/notification")
@Slf4j
public class NotificationController {

    // 用来存储所有活跃的 SSE 连接（线程安全）
    public static final CopyOnWriteArrayList<SseEmitter> EMITTERS = new CopyOnWriteArrayList<>();

    @GetMapping("/stream")
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L); // 0 表示不超时，一直连着

        // 添加进列表
        EMITTERS.add(emitter);

        // 移除逻辑（当连接断开或完成时）
        emitter.onCompletion(() -> EMITTERS.remove(emitter));
        emitter.onTimeout(() -> EMITTERS.remove(emitter));
        emitter.onError((e) -> EMITTERS.remove(emitter));

        return emitter;
    }

    /**
     * 工具方法：向所有在线用户发送消息
     */
    public static void broadcast(String event, Object data) {
        for (SseEmitter emitter : EMITTERS) {
            try {
                emitter.send(SseEmitter.event().name(event).data(data));
            } catch (Exception e) {
                // 发送失败说明连接断了，移除它
                EMITTERS.remove(emitter);
            }
        }
    }
}