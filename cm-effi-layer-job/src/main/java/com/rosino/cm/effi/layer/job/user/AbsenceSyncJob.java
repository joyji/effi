package com.rosino.cm.effi.layer.job.user;

import cn.hutool.core.bean.BeanUtil;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyAbsenceDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserAbsenceDO;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyAbsenceMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserAbsenceMapper;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-06 13:33
 * @Description：
 */
@Slf4j
@Component
public class AbsenceSyncJob {

    @Autowired
    private FyAbsenceMapper fyAbsenceMapper;

    @Autowired
    private UserAbsenceMapper userAbsenceMapper;

    @XxlJob("absenceSyncJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始同步假单数据给方云<<<<<");
        log.info(">>>>>开始同步假单数据给方云<<<<<---{}", new Date());

        /*String param = XxlJobHelper.getJobParam(); // 获取参数
       log.info("项目参数：{}", param);*/
        try {
            fyAbsenceMapper.truncateTable();
            List<UserAbsenceDO> absenceDOList = userAbsenceMapper.selectAll();
            List<FyAbsenceDO> fyAbsenceDOS = BeanUtil.copyToList(absenceDOList, FyAbsenceDO.class);
            fyAbsenceMapper.insertOrUpdate(fyAbsenceDOS,fyAbsenceDOS.size());
            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束方云同步假单数据<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束方云同步假单数据<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("方云同步假单数据异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }


    }
}
