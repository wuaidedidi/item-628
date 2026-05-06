package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.PageResult;
import com.warehouse.entity.User;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.UserMapper;
import com.warehouse.util.JwtUtil;
import com.warehouse.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public Map<String, Object> login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }
        
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        
        return result;
    }
    
    public void register(User user) {
        if (!StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getPassword())) {
            throw new BusinessException("用户名和密码不能为空");
        }
        
        // 检查用户名是否已存在
        Long count = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())
        );
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(0); // 默认普通用户
        user.setStatus(1); // 默认启用
        
        userMapper.insert(user);
    }
    
    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return sanitizeUser(user);
    }
    
    public User getCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw BusinessException.unauthorized("未登录");
        }
        return getById(userId);
    }
    
    public PageResult<User> page(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> result = userMapper.selectPage(page, wrapper);
        result.getRecords().forEach(this::sanitizeUser);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public void save(User user) {
        if (user.getId() == null) {
            // 新增
            Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())
            );
            if (count > 0) {
                throw new BusinessException("用户名已存在");
            }
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userMapper.insert(user);
        } else {
            // 更新
            User existingUser = userMapper.selectById(user.getId());
            if (existingUser == null) {
                throw BusinessException.notFound("用户不存在");
            }
            
            // 检查用户名是否被其他用户使用
            Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, user.getUsername())
                    .ne(User::getId, user.getId())
            );
            if (count > 0) {
                throw new BusinessException("用户名已被使用");
            }
            
            // 不更新密码字段
            user.setPassword(null);
            userMapper.updateById(user);
        }
    }
    
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }
    
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }
    
    public void updateStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        
        // 不允许禁用管理员自己
        if (userId.equals(UserContext.getUserId()) && status == 0) {
            throw new BusinessException("不能禁用当前登录用户");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    public void delete(Long id) {
        // 不允许删除管理员自己
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException("不能删除当前登录用户");
        }
        
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        
        userMapper.deleteById(id);
    }
    
    public void updateProfile(User user) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw BusinessException.unauthorized("未登录");
        }
        
        User existingUser = userMapper.selectById(currentUserId);
        if (existingUser == null) {
            throw BusinessException.notFound("用户不存在");
        }
        
        // 只允许更新部分字段
        existingUser.setNickname(user.getNickname());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setAvatar(user.getAvatar());
        
        userMapper.updateById(existingUser);
    }
    
    private User sanitizeUser(User user) {
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
