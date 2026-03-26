package com.rosino.cm.effi.layer.job.user;

import com.rosino.cm.effi.layer.service.user.UserService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-16 17:28
 * @Description：
 */
@Slf4j
@Component
public class UserSyncJob {

    @Autowired
    private UserService userService;

    @XxlJob("userSyncJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始初始化用户数据<<<<<");
        log.info(">>>>>开始初始化用户数据<<<<<---{}", new Date());

        /*String param = XxlJobHelper.getJobParam(); // 获取参数
       log.info("项目参数：{}", param);*/
        try {
            userService.syncUserInfo();

            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束更新用户数据<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束更新用户数据<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("项目同步异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }


    }
}
