package com.warehouse.config;

import com.warehouse.entity.User;
import com.warehouse.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        // 确保admin用户密码正确
        User admin = userMapper.selectById(1L);
        if (admin != null && !passwordEncoder.matches("123456", admin.getPassword())) {
            log.info("正在初始化管理员密码...");
            admin.setPassword(passwordEncoder.encode("123456"));
            userMapper.updateById(admin);
            log.info("管理员密码初始化完成");
        }
        
        // 确保普通用户密码正确
        User user = userMapper.selectById(2L);
        if (user != null && !passwordEncoder.matches("123456", user.getPassword())) {
            log.info("正在初始化普通用户密码...");
            user.setPassword(passwordEncoder.encode("123456"));
            userMapper.updateById(user);
            log.info("普通用户密码初始化完成");
        }
    }
}
