package com.eviltoxin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eviltoxin.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据手机号查询用户
     */
    @Select("select * from user where phone = #{phone}")
    User getByPhone(String phone);
}
