package com.eviltoxin.exception;

import com.eviltoxin.constant.MessageConstant;

public class AccountErrorException extends BaseException {

    public AccountErrorException() {
        super(MessageConstant.ACCOUNT_ERROR);
    }

    public AccountErrorException(String message){
        super(message);
    }
}
