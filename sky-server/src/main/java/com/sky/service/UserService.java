package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;

import java.util.Map;

public interface UserService {
    User wxLogin(UserLoginDTO userLoginDTO);
}
