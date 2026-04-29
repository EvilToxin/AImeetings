package com.eviltoxin.controller;

import com.eviltoxin.dto.UserLoginDTO;
import com.eviltoxin.dto.UserRegisterDTO;
import com.eviltoxin.entity.User;
import com.eviltoxin.result.Result;
import com.eviltoxin.service.UserService;
import com.eviltoxin.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     * @param userLoginDTO 用户登录信息
     * @return 用户视图对象
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        UserVO userVO = userService.login(userLoginDTO);
        return Result.success(userVO);
    }

    /**
     * 用户注册
     * @param userRegisterDTO 用户注册信息
     * @return 注册成功
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@RequestBody UserRegisterDTO userRegisterDTO) {
        userService.register(userRegisterDTO);

        return Result.success();
    }
}
