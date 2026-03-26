package com.rosino.cm.effi.layer.service.impl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rosino.cm.effi.layer.service.BaseService;

/**
 * 基础服务实现类
 * @param <M> Mapper 类型
 * @param <T> Entity 类型
 */
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements BaseService<T> {
    // 继承 MyBatis-Plus 的 ServiceImpl，提供基础的 CRUD 操作
}