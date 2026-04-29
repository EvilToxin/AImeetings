package com.eviltoxin.service;

public interface AliyunSpeechService {

    /**
     * 提交长语音识别任务
     */
    String submitTranscriptionTask(String audioFilePath);
}
