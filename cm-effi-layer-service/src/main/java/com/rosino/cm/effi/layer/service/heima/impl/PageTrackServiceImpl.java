package com.rosino.cm.effi.layer.service.heima.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.aliyuncs.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.framework.common.util.servlet.ServletUtils;
import com.rosino.biz.mit.framework.web.core.util.WebFrameworkUtils;
import com.rosino.cm.effi.layer.common.vo.heima.PageTrackReqVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.PageTrackDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.PageTrackMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.heima.PageTrackService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 页面访问埋点 Service 实现类
 */
@Service
@Slf4j
@AllArgsConstructor
public class PageTrackServiceImpl implements PageTrackService {

    final private PageTrackMapper pageTrackMapper;
    final private UserMapper userMapper;

    @Override
    public void trackPage(PageTrackReqVO reqVO) {
        // 1. VO 转 DO
        PageTrackDO trackDO = BeanUtil.copyProperties(reqVO, PageTrackDO.class);

        // 2. 获取 Request 及其元数据
        HttpServletRequest request = ServletUtils.getRequest();
        if (request == null) {
            log.warn("[PageTrack] Request is null, skip tracking");
            return;
        }
        // 3. 自动提取环境变量 (IP 和 UA)
        String ip = getRequestIp();
        String uaStr = request.getHeader("User-Agent");
        trackDO.setIp(ip);
        trackDO.setUa(uaStr);

        // 4. 解析 UA (系统、浏览器、是否手机)
        parseUA(uaStr, trackDO);

        // 5. 补充用户信息 (OneID 和 姓名)
        String oneId = StringUtils.isEmpty(WebFrameworkUtils.getLoginUserUniqueId())?reqVO.getOneId():WebFrameworkUtils.getLoginUserUniqueId();
        trackDO.setOneId(oneId);
        UserDO user = userMapper.selectOne(new LambdaQueryWrapper<UserDO>().eq(UserDO::getOneId, oneId));
        trackDO.setUserName(user.getUserName());

        // 6. 入库
        pageTrackMapper.insert(trackDO);
        log.info("[PageTrack] User: {}, Page: {}, IP: {}", trackDO.getUserName(), trackDO.getPageName(), trackDO.getIp());
    }

    private String getRequestIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
        return getRequestIp(request);
    }


    private String getRequestIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = getLocalhostIp();
        }
        return ip;
    }

    private String getLocalhostIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException unknownHostException) {

            return null;
        }
    }

    /**
     * 解析 UA 字符串并填充到 PageTrackDO
     */
    private void parseUA(String uaString, PageTrackDO trackDO) {
        if (uaString == null || uaString.isEmpty()) {
            return;
        }
        UserAgent ua = UserAgentUtil.parse(uaString);
        trackDO.setOsName(ua.getOs().getName());
        trackDO.setBrowserName(ua.getBrowser().getName());
        trackDO.setBrowserVersion(ua.getVersion());
        trackDO.setIsMobile(ua.isMobile() ? 1 : 0);
        // 如果想存更细致的平台名作为 deviceModel 的参考
        trackDO.setDeviceModel(ua.getPlatform().getName());
    }
}
