package com.rosino.cm.effi.layer.job.user;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.rosino.biz.mit.bus.common.dto.SyncPostReqDTO;
import com.rosino.cm.effi.layer.client.bus.BusPostClientService;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.PostMapper;
import com.rosino.cm.effi.layer.service.user.PostService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-06 10:34
 * @Description：
 */
@Slf4j
@Component
public class UserPostJob {

    @Autowired
    private BusPostClientService busPostClientService;

    @Autowired
    private PostService postService;

    @Autowired
    private PostMapper postMapper;


    @XxlJob("userPostJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始更新岗位信息<<<<<");
        log.info(">>>>>开始更新岗位信息<<<<<---{}", new Date());
        try {
            generateAllPost();
        } catch (Exception e) {
            log.error("岗位信息更新失败", e);
            throw new RuntimeException(e);
        }

        log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束更新岗位信息<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
        XxlJobHelper.log(">>>>>结束更新岗位信息<<<<<");
        XxlJobHelper.handleSuccess();

    }

    @Transactional
    protected void generateAllPost() {
        List<SyncPostReqDTO> allJobList = busPostClientService.getAllOrgList();
        if (CollectionUtils.isNotEmpty(allJobList)) {
            //先删除所有岗位
            postMapper.deleteAllPost();
            allJobList.forEach(
                    dto -> {
                        log.info(">>>>>开始更新岗位信息<<<<<,岗位名称:{}", dto.getJobName());
                        int i = postService.saveOrUpdatePost(dto);
                        log.info(">>>>>结束更新岗位信息<<<<<,岗位名称:{}", dto.getJobName());
                    }
            );
        }
    }
}
