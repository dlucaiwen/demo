package com.dlucaiwen.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dlucaiwen.user.entity.UserEntity;
import com.dlucaiwen.user.mapper.UserEntityMapper;
import com.dlucaiwen.user.service.IUserEntityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户 服务实现类
 * </p>
 *
 * @author dlucaiwen
 * @since 2025-08-26
 */
@Service
public class UserEntityServiceImpl extends ServiceImpl<UserEntityMapper, UserEntity> implements IUserEntityService {

    public List<UserEntity> queryByIdRange(long minId, int limit) {
        return this.baseMapper.selectList(
                new LambdaQueryWrapper<UserEntity>()
                        .gt(UserEntity::getId, minId)   // 查询 ID 大于 minId 的记录
                        .orderByAsc(UserEntity::getId) // 按 ID 升序排序
                        .last("LIMIT " + limit  )  // 限制查询条数
        );
    }


}

