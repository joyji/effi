package com.rosino.cm.effi.layer.client.metric.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.rosino.cm.effi.layer.client.metric.MetricClientService;
import com.rosino.cm.effi.layer.dal.config.MetricProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 效能指标系统客户端服务实现
 */
@Slf4j
@Service
public class MetricClientServiceImpl implements MetricClientService {

    @Autowired
    private MetricProperties metricProperties;

    @Override
    public String getLoginToken() {
        try {
            // 从配置中获取参数
            String url = metricProperties.getLoginUrl();
            String userId = metricProperties.getUserId();
            String token = metricProperties.getToken();
            String from = metricProperties.getFrom();

            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("token", token);
            params.put("from", from);

            // 使用 HttpUtil 发起 POST 请求
            String responseStr = HttpUtil.post(url, params);
            log.info("效能指标系统登录响应: {}", responseStr);

            // 解析响应
            JSONObject response = JSONObject.parseObject(responseStr);

            // 检查响应码
            if (response.getInteger("code") != null && response.getInteger("code") == 0) {
                // 从 map 字段中获取 token
                JSONObject mapData = response.getJSONObject("map");
                if (mapData != null && mapData.containsKey("token")) {
                    String responseToken = mapData.getString("token");
                    log.info("成功获取token: {}", responseToken);
                    return responseToken;
                }
            }
            
            log.error("登录失败: {}", response.getString("msg"));
            return null;
        } catch (Exception e) {
            log.error("获取登录token失败", e);
            return null;
        }
    }
}
