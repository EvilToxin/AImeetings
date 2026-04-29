package com.eviltoxin.service.impl;

import com.eviltoxin.config.JwtProperties;
import com.eviltoxin.constant.MessageConstant;
import com.eviltoxin.dto.UserLoginDTO;
import com.eviltoxin.dto.UserRegisterDTO;
import com.eviltoxin.entity.User;
import com.eviltoxin.exception.AccountErrorException;
import com.eviltoxin.exception.PasswordErrorException;
import com.eviltoxin.exception.PhoneErrorException;
import com.eviltoxin.mapper.UserMapper;
import com.eviltoxin.service.UserService;
import com.eviltoxin.utils.JwtUtil;
import com.eviltoxin.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 用户登录
     */
    public UserVO login(UserLoginDTO userLoginDTO) {
        String phone = userLoginDTO.getPhone();
        String password = userLoginDTO.getPassword();

        // 手机号、密码不能为空
        if(phone == null || phone.isEmpty()){
            throw new AccountErrorException(MessageConstant.PHONE_IS_EMPTY);
        }
        if(password == null || password.isEmpty()){
            throw new PasswordErrorException(MessageConstant.PASSWORD_IS_EMPTY);
        }

        User user = userMapper.getByPhone(phone);

        // 用户不存在
        if(user == null){
            throw new AccountErrorException(MessageConstant.USER_NOT_EXIST);
        }

        // 密码错误
        if(user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())){
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 生成JWT Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        String token = JwtUtil.generateToken(
                jwtProperties.getUserSecret(),
                jwtProperties.getUserExpiration(),
                claims
        );

        return UserVO.builder()
                .userName(user.getUserName())
                .avatarUrl(user.getAvatarUrl())
                .storageUsed(user.getStorageUsed())
                .token(token)
                .build();
    }

    /**
     * 用户注册
     */
    public void register(UserRegisterDTO userRegisterDTO) {
        String phone = userRegisterDTO.getPhone();
        String username = userRegisterDTO.getUserName();
        String password = userRegisterDTO.getPassword();

        if(phone == null || phone.isEmpty()){
            throw new PhoneErrorException(MessageConstant.PHONE_IS_EMPTY);
        }
        if(username == null || username.isEmpty()){
            throw new AccountErrorException(MessageConstant.USERNAME_IS_EMPTY);
        }
        if(password == null || password.isEmpty()){
            throw new PasswordErrorException(MessageConstant.PASSWORD_IS_EMPTY);
        }

        // 检查手机号是否已注册
        if (userMapper.getByPhone(phone) != null) {
            throw new PhoneErrorException(MessageConstant.PHONE_IS_EXIST);
        }

        Long userId = System.nanoTime();

        String encodedPassword = passwordEncoder.encode(password);

        User user = User.builder()
                .userId(userId)
                .phone(phone)
                .userName(username)
                .password(encodedPassword)
                .storageUsed(new java.math.BigDecimal("0.00"))
                .accountStatus(1)
                .loginAttempts(0)
                .isDeleted(false)
                .build();

        userMapper.insert(user);
    }
}
