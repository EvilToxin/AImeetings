package com.eviltoxin.service.impl;

import com.alibaba.dashscope.audio.asr.transcription.*;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.eviltoxin.service.AliyunSpeechService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class AliyunSpeechServiceImpl implements AliyunSpeechService {

    @Value("${aliyun.dashscope.api-key}")
    private String apiKey;
    @Value("${aliyun.dashscope.model}")
    private String model;
    @Value("${aliyun.oss.endpoint}")
    private String ossEndpoint;
    @Value("${aliyun.oss.access-key-id}")
    private String ossAccessKeyId;
    @Value("${aliyun.oss.access-key-secret}")
    private String ossAccessKeySecret;
    @Value("${aliyun.oss.bucket-name}")
    private String ossBucketName;


    public String submitTranscriptionTask(String audioFileUrl) {
        try {
            if (audioFileUrl == null || audioFileUrl.isEmpty()) {
                throw new RuntimeException("音频文件路径不能为空");
            }

            // 1. 如果是 OSS URL，转换为带签名的临时访问链接
            String finalUrl = audioFileUrl;
            boolean isOss = audioFileUrl.contains(ossBucketName);

            if (isOss) {
                // 正确提取 ObjectKey 的方法：找到 ".com/" 后面的内容
                int comIndex = audioFileUrl.indexOf(".com/");
                if (comIndex != -1) {
                    String objectKey = audioFileUrl.substring(comIndex + 5); // 5 是 ".com/" 的长度
                    // 如果 objectKey 里还包含查询参数（如 ?Expires=...），需要去掉
                    if (objectKey.contains("?")) {
                        objectKey = objectKey.substring(0, objectKey.indexOf("?"));
                    }
                    finalUrl = generatePresignedUrl(objectKey);
                }
            }

            // 2. 构建转写参数
            TranscriptionParam param = TranscriptionParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .fileUrls(List.of(finalUrl))
                    .parameter("diarization_enabled", true) // 开启说话人分离
                    .parameter("speaker_count", 2) // 预设说话人数（根据你的需求，不超过4人）
                    .build();

            // 3. 提交任务并等待完成
            Transcription transcription = new Transcription();
            TranscriptionResult result = transcription.asyncCall(param);


            result = transcription.wait(TranscriptionQueryParam.FromTranscriptionParam(param, result.getTaskId()));

            // 4. 获取结果
            List<TranscriptionTaskResult> taskResultList = result.getResults();
            if (taskResultList == null || taskResultList.isEmpty()) {
                throw new RuntimeException("转写结果为空，任务状态: " + result.getTaskStatus());
            }

            TranscriptionTaskResult taskResult = taskResultList.get(0);

            // 检查是否有错误信息
            if (taskResult.getMessage() != null && !taskResult.getMessage().isEmpty()) {
                log.error("转写任务返回错误信息: {}", taskResult.getMessage());
            }

            String transcriptionUrl = taskResult.getTranscriptionUrl();
            if (transcriptionUrl == null || transcriptionUrl.isEmpty()) {
                throw new RuntimeException("转写结果 URL 为空");
            }

            return downloadJsonFromUrl(transcriptionUrl);

        } catch (Exception e) {
            log.error("语音转写失败", e);
            throw new RuntimeException("语音转写失败: " + e.getMessage());
        }
    }

    /**
     * 生成带签名的临时访问 URL（有效期 1 小时）
     */
    private String generatePresignedUrl(String objectKey) {
        OSS ossClient = new OSSClientBuilder().build(ossEndpoint, ossAccessKeyId, ossAccessKeySecret);
        try {
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000L);
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(ossBucketName, objectKey);
            request.setExpiration(expiration);
            URL url = ossClient.generatePresignedUrl(request);
            return url.toString();
        } finally {
            ossClient.shutdown();
        }
    }

    /**
     * 从 URL 下载 JSON 内容
     */
    private String downloadJsonFromUrl(String urlString) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(urlString).openConnection();
        connection.setRequestMethod("GET");
        connection.connect();

        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line);
        }
        reader.close();

        return result.toString();
    }
}
