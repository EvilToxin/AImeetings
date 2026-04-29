package com.eviltoxin.exception;

import com.eviltoxin.constant.MessageConstant;

public class MeetingErrorException extends BaseException {

    public MeetingErrorException() {
        super(MessageConstant.MEETING_NOT_EXIST);
    }

    public MeetingErrorException(String message) {
        super(message);
    }
}
