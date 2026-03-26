package com.rosino.cm.effi.layer.job.itsm;

import com.rosino.cm.effi.layer.service.itsm.ItsmService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @Author: ex-caotan
 * @CreateTime: 2025-10-29 13:42
 * @Description： 开始同步ITSM工单数据
 */
@Slf4j
@Component
public class ItsmRecordSyncJob {

    @Autowired
    private ItsmService itsmService;


    @XxlJob("itsmRecordSyncJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始同步ITSM工单数据<<<<<");
        log.info(">>>>>开始同步ITSM工单数据<<<<<---{}", new Date());
        try {
            itsmService.dispatcher();
            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束开始同步ITSM工单数据<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束开始同步ITSM工单数据<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("项目同步异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }
    }
}
