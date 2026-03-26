package com.rosino.cm.effi.layer.client.system.impl;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.system.common.dto.user.AdminUserRespDTO;
import com.rosino.biz.mit.system.facade.api.user.AdminUserApi;
import com.rosino.cm.effi.layer.client.system.SystemUserClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-16 17:34
 * @Description：
 */
@Service
@Slf4j
public class SystemUserClientServiceImpl implements SystemUserClientService {

    @Autowired
    private AdminUserApi adminUserApi;

    @Override
    public List<AdminUserRespDTO> getUserList(List<Long> ids) {
        try {
            CommonResult result = adminUserApi.getUserList(ids);
            return (List<AdminUserRespDTO>) result.getData();
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            throw new RuntimeException(e.getMessage());
        }

    }
}
