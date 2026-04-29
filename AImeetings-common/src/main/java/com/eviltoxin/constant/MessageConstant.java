package com.eviltoxin.constant;

/**
 * 消息常量
 */
public class MessageConstant {

    /**
     * 用户相关
     */
    public static final String ACCOUNT_ERROR = "账号异常";
    public static final String PHONE_IS_EMPTY = "手机号不能为空";
    public static final String USERNAME_IS_EMPTY = "用户名不能为空";
    public static final String PASSWORD_IS_EMPTY = "密码不能为空";
    public static final String USER_NOT_EXIST = "用户不存在";
    public static final String PASSWORD_ERROR = "密码错误";
    public static final String PHONE_IS_EXIST = "手机号已注册";

    /**
     * 会议相关
     */
    public static final String MEETING_NOT_EXIST = "会议不存在";
    public static final String MEETING_NAME_IS_EMPTY = "会议名称不能为空";
    public static final String AUDIO_IS_EXIST = "录音文件已存在";
    public static final String AUDIO_IS_EMPTY = "录音文件不能为空";
    public static final String AUDIONAME_IS_EMPTY = "录音名称不能为空";
    public static final String AUDIOTYPE_NOT_SUPPORT = "录音格式不支持";
    public static final String AUDIOSIZE_TOO_LARGE = "录音文件过大";
    public static final String ATTACHMENTNAME_IS_EMPTY = "附件名称不能为空";
    public static final String ATTACHMENTTYPE_NOT_SUPPORT = "附件格式不支持";
    public static final String ATTACHMENTSIZE_TOO_LARGE = "附件文件过大";
    public static final String ATTACHMENTAMOUNT_TOO_MANY = "附件文件过多";
    public static final String UPLOAD_AUDIO_FAILED = "上传录音失败";
    public static final String UPLOAD_ATTACHMENT_FAILED = "上传附件失败";

    /**
     * 录音转写相关
     */
    public static final String AUDIO_NOT_EXIST = "录音不存在";
    public static final String TRANSCRIPTION_NOT_EXIST = "转写不存在";
    public static final String TRANSCRIPTION_UPDATE_FAILED = "编辑转写失败";
    public static final String MINUTES_UPDATE_FAILED = "编辑纪要失败";
    public static final String TRANSCRIPTION_IS_EMPTY = "转写内容为空";
}
