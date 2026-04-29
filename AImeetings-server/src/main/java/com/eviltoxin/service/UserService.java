package com.eviltoxin.service;

import com.eviltoxin.dto.UserLoginDTO;
import com.eviltoxin.dto.UserRegisterDTO;
import com.eviltoxin.vo.UserVO;

public interface UserService {

    /**
     * 用户登录
     */
    UserVO login(UserLoginDTO userLoginDTO);

    /**
     * 用户注册
     */
    void register(UserRegisterDTO userRegisterDTO);

}
