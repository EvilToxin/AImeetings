package com.eviltoxin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eviltoxin.config.FileUploadProperties;
import com.eviltoxin.constant.MessageConstant;
import com.eviltoxin.context.BaseContext;
import com.eviltoxin.entity.Meeting;
import com.eviltoxin.entity.MeetingAttachment;
import com.eviltoxin.entity.MeetingAudio;
import com.eviltoxin.exception.MeetingErrorException;
import com.eviltoxin.mapper.MeetingAttachmentMapper;
import com.eviltoxin.mapper.MeetingAudioMapper;
import com.eviltoxin.mapper.MeetingMapper;
import com.eviltoxin.service.MeetingAudioService;
import com.eviltoxin.utils.OssUtil;
import com.eviltoxin.vo.MeetingAttachmentVO;
import com.eviltoxin.vo.MeetingAudioVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class MeetingAudioServiceImpl implements MeetingAudioService {

    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private MeetingAudioMapper meetingAudioMapper;
    @Autowired
    private MeetingAttachmentMapper meetingAttachmentMapper;
    @Autowired
    private FileUploadProperties fileUploadProperties;
    @Autowired
    private OssUtil ossUtil;

    /**
     * 查询会议录音
     */
    public MeetingAudioVO queryAudio(Long meetingId){
        return meetingAudioMapper.queryAudio(meetingId, BaseContext.getCurrentId());
    }

    /**
     * 查询会议附件
     */
    public List<MeetingAttachmentVO> queryAttachments(Long meetingId){
        return meetingAttachmentMapper.queryAttachments(meetingId, BaseContext.getCurrentId());
    }

    /**
     * 上传会议录音
     */
    public MeetingAudioVO uploadAudio(Long meetingId, MultipartFile file) {

        // 校验文件是否为空
        if (file == null || file.isEmpty()) {
            throw new MeetingErrorException(MessageConstant.AUDIO_IS_EMPTY);
        }

        // 校验会议是否存在且属于当前用户
        validateMeetingOwnership(meetingId, BaseContext.getCurrentId());

        // 校验是否已存在录音文件（每个会议只能上传1个）
        LambdaQueryWrapper<MeetingAudio> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MeetingAudio::getMeetingId, meetingId);
        Long audioCount = meetingAudioMapper.selectCount(queryWrapper);
        if (audioCount > 0) {
            throw new MeetingErrorException(MessageConstant.AUDIO_IS_EXIST);
        }

        // 校验文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new MeetingErrorException(MessageConstant.AUDIONAME_IS_EMPTY);
        }

        // 获取配置信息
        List<String> allowedTypes = Arrays.asList(fileUploadProperties.getAudioAllowedTypes().split(","));
        Long maxSize = fileUploadProperties.getAudioMaxSize();

        // 校验文件格式
        String fileExtension = validateFileType(originalFilename, allowedTypes, MessageConstant.AUDIOTYPE_NOT_SUPPORT);

        // 校验文件大小
        validateFileSize(file.getSize(), maxSize, MessageConstant.AUDIOSIZE_TOO_LARGE);

        //保存录音文件到阿里OSS
        String ossUrl;
        try {
            ossUrl = ossUtil.upload(file, "audio/");
        } catch (IOException e) {
            log.error("上传音频到 OSS 失败", e);
            throw new MeetingErrorException(MessageConstant.UPLOAD_AUDIO_FAILED);
        }

        // 保存录音记录到数据库
        Long audioId = System.nanoTime();
        MeetingAudio meetingAudio = MeetingAudio.builder()
                .audioId(audioId)
                .meetingId(meetingId)
                .audioName(originalFilename)
                .audioSize(new BigDecimal(file.getSize()))
                .filePath(ossUrl)
                .isDeleted(false)
                .build();
        meetingAudioMapper.insert(meetingAudio);

        // 返回 VO 对象
        return MeetingAudioVO.builder()
                .audioId(meetingAudio.getAudioId())
                .audioName(meetingAudio.getAudioName())
                .audioSize(meetingAudio.getAudioSize())
                .uploadTime(meetingAudio.getUploadTime())
                .build();
    }

    /**
     * 批量上传会议附件文件
     */
    public List<MeetingAttachmentVO> uploadAttachments(Long meetingId, List<MultipartFile> files) {

        // 校验会议是否存在且属于当前用户
        validateMeetingOwnership(meetingId, BaseContext.getCurrentId());

        // 如果文件列表为空，删除所有附件记录
        if (files == null || files.isEmpty()) {
            deleteAllAttachments(meetingId);
            return List.of();
        }

        // 校验附件数量限制
        int maxCount = fileUploadProperties.getAttachmentMaxCount();
        if (files.size() > maxCount) {
            throw new MeetingErrorException(MessageConstant.ATTACHMENTAMOUNT_TOO_MANY);
        }

        // 获取配置信息
        List<String> allowedTypes = Arrays.asList(fileUploadProperties.getAttachmentAllowedTypes().split(","));
        Long maxSize = fileUploadProperties.getAttachmentMaxSize();

        // 先删除旧附件
        deleteAllAttachments(meetingId);

        // 批量校验每个附件文件
        List<MeetingAttachment> attachments = files.stream().map(file -> {

            // 校验文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                throw new MeetingErrorException(MessageConstant.ATTACHMENTNAME_IS_EMPTY);
            }

            // 校验文件格式
            String fileExtension = validateFileType(originalFilename, allowedTypes, MessageConstant.ATTACHMENTTYPE_NOT_SUPPORT);

            // 校验文件大小
            validateFileSize(file.getSize(), maxSize, MessageConstant.ATTACHMENTSIZE_TOO_LARGE);

            //保存附件到阿里OSS
            String ossUrl;
            try {
                ossUrl = ossUtil.upload(file, "attachment/");
            } catch (IOException e) {
                log.error("上传附件到 OSS 失败", e);
                throw new MeetingErrorException(MessageConstant.UPLOAD_ATTACHMENT_FAILED);
            }

            // 构建附件实体对象
            Long attachmentId = System.nanoTime();
            return MeetingAttachment.builder()
                    .attachmentId(attachmentId)
                    .meetingId(meetingId)
                    .attachmentName(originalFilename)
                    .attachmentSize(new BigDecimal(file.getSize()))
                    .filePath(ossUrl)
                    .fileType(fileExtension)
                    .isDeleted(false)
                    .build();
        }).toList();

        // 批量保存到数据库
        if (!attachments.isEmpty()) {
            meetingAttachmentMapper.insertBatch(attachments);
        }

        // 转换为 VO 列表并返回
        return attachments.stream().map(attachment ->
                MeetingAttachmentVO.builder()
                        .attachmentName(attachment.getAttachmentName())
                        .attachmentSize(attachment.getAttachmentSize())
                        .uploadTime(attachment.getUploadTime())
                        .build()
        ).toList();
    }





    /**
     * 功能：校验会议是否存在且属于当前用户
     */
    private void validateMeetingOwnership(Long meetingId, Long userId) {
        LambdaQueryWrapper<Meeting> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Meeting::getMeetingId, meetingId)
                .eq(Meeting::getUserId, userId);
        Long count = meetingMapper.selectCount(queryWrapper);
        if (count == 0) {
            throw new MeetingErrorException(MessageConstant.MEETING_NOT_EXIST);
        }
    }

    /**
     * 功能：校验文件格式
     */
    private String validateFileType(String filename, List<String> allowedTypes, String errorPrefix) {
        String fileExtension = FilenameUtils.getExtension(filename).toLowerCase();
        if (!allowedTypes.contains(fileExtension)) {
            throw new MeetingErrorException(errorPrefix + "：" + fileExtension);
        }
        return fileExtension;
    }

    /**
     * 功能：校验文件大小
     */
    private void validateFileSize(long fileSize, long maxSize, String errorPrefix) {
        if (fileSize > maxSize) {
            throw new MeetingErrorException(errorPrefix + "，最大允许" + (maxSize / 1024 / 1024) + "MB");
        }
    }

    /**
     * 功能：生成文件路径
     */
    private String generateFilePath(String basePath, String fileExtension) {
        return basePath + UUID.randomUUID().toString() + "." + fileExtension;
    }

    /**
     * 功能：保存文件到磁盘
     */
    private Boolean saveFile(MultipartFile file, String filePath) {
        File destFile = new File(filePath);
        // 创建文件目录
        if (!destFile.getParentFile().exists()) {
            boolean created = destFile.getParentFile().mkdirs();
            if (!created) {
                log.error("创建文件目录失败: {}", destFile.getParentFile().getAbsolutePath());
                return false;
            }
        }
        // 保存文件
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            // 删除残留文件
            if (destFile.exists()) {
                boolean deleted = destFile.delete();
                if (!deleted) {
                    log.error("删除残留文件失败：{}", destFile.getAbsolutePath());
                }
            }
            return false;
        }
        return true;
    }

    /**
     * 功能：删除会议的所有附件记录
     */
    private void deleteAllAttachments(Long meetingId) {
        LambdaQueryWrapper<MeetingAttachment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MeetingAttachment::getMeetingId, meetingId);
        meetingAttachmentMapper.delete(queryWrapper);
    }
}
