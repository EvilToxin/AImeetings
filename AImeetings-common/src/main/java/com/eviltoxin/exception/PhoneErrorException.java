package com.eviltoxin.exception;

import com.eviltoxin.constant.MessageConstant;

public class PhoneErrorException extends BaseException{

    public PhoneErrorException(){
        super(MessageConstant.PHONE_IS_EMPTY);
    }

    public PhoneErrorException(String message){
        super(message);
    }
}
