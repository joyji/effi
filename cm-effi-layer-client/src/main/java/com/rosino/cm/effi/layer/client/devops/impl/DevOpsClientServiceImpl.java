package com.rosino.cm.effi.layer.client.devops.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.rosino.cm.effi.layer.client.devops.DevOpsClientService;
import com.rosino.cm.effi.layer.dal.config.DevOpsConfigProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: yangxin
 * @CreateTime: 2026-01-03 21:35
 * @Description：
 */
@Service
@Slf4j
public class DevOpsClientServiceImpl implements DevOpsClientService {

    @Autowired
    private DevOpsConfigProperties devOpsConfig;


    /**
     * 按成员获取项目列表
     * https://devops.rosino.com/enterprises/2/members/102/programs?page=1&per_page=10
     * @return
     */
    @Override
    public String getProgramListByMemberId(String memberId) {
        HttpResponse httpResponse = HttpRequest.get(devOpsConfig.getProgramMemberUrl() + memberId + "/programs?page=1&per_page=10&access_token=" + devOpsConfig.getAccessToken()).timeout(-1).execute();
        if (httpResponse.isOk()) {
            return httpResponse.body();
        }
        log.error("获取工作项详情失败 ident:{} response:{}", memberId, httpResponse);
        return null;
    }


}
