package com.dlucaiwen.user.service;

import com.dlucaiwen.user.entity.UserEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 用户 服务类
 * </p>
 *
 * @author dlucaiwen
 * @since 2025-08-26
 */

public interface IUserEntityService extends IService<UserEntity> {

    List<UserEntity> queryByIdRange(long minId, int limit);
}

