package com.rosino.cm.effi.layer.client.itsm.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.rosino.cm.effi.layer.client.itsm.config.ItsmConfig;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * ITSM api 请求service
 */
@Slf4j
public abstract class AbstractItsmApiReqService {
    @Autowired
    private ItsmConfig itsmClientConfig;

    @SneakyThrows
    protected String sendPostRequest(Object param, String url) {
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost request = new HttpPost(url);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("authtoken", itsmClientConfig.getAuthtoken());

        log.info("ITSM:{}请求入参:{}", url, JSONObject.toJSONString(param));
        StringEntity entity = new StringEntity(JSONObject.toJSONString(param), ContentType.APPLICATION_JSON);
        request.setEntity(entity);
        CloseableHttpResponse response = client.execute(request);
        String respJson = new String(response.getEntity().getContent().readAllBytes());
        log.info("ITSM{}响应:{}", request.getURI(), StrUtil.maxLength(respJson, 1000));
        return respJson;
    }

    @SneakyThrows
    protected String sendGetRequest(Map<String, String> params, String url) {
        CloseableHttpClient client = HttpClients.createDefault();
        URIBuilder builder = new URIBuilder(url);
        // 循环设置参数
        for (Map.Entry<String, String> entry : params.entrySet()) {
            builder.setParameter(entry.getKey(), entry.getValue());
        }
        HttpGet request = new HttpGet(builder.build());
        request.setHeader("authtoken", itsmClientConfig.getAuthtoken());

        log.info("ITSM:{}请求:{}", url);
        CloseableHttpResponse response = client.execute(request);
        String respJson = new String(response.getEntity().getContent().readAllBytes());
        log.info("ITSM{}响应:{}", request.getURI(), StrUtil.maxLength(respJson, 1000));
        return respJson;
    }

    @SneakyThrows
    protected String sendGetRequest(Map<String, String> params, Map<String, String> headers, String url) {
        CloseableHttpClient client = HttpClients.createDefault();
        URIBuilder builder = new URIBuilder(url);
        // 循环设置参数
        for (Map.Entry<String, String> entry : params.entrySet()) {
            builder.setParameter(entry.getKey(), entry.getValue());
        }
        HttpGet request = new HttpGet(builder.build());
        request.setHeader("authtoken", itsmClientConfig.getAuthtoken());
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            request.setHeader(entry.getKey(), entry.getValue());
        }

        log.info("ITSM:{}请求:{}", url);
        CloseableHttpResponse response = client.execute(request);
        String respJson = new String(response.getEntity().getContent().readAllBytes());
        log.info("ITSM{}响应:{}", request.getURI(), StrUtil.maxLength(respJson, 1000));
        return respJson;
    }
}
