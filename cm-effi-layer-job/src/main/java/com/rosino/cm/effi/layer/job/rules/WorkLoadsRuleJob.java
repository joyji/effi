package com.rosino.cm.effi.layer.job.rules;

import com.rosino.biz.mit.wecom.common.dto.tencent.WecomMarkDownMsgReqDTO;
import com.rosino.biz.mit.wecom.common.enums.ThirdClientEnum;
import com.rosino.cm.effi.layer.client.infra.InfraHolidayClientService;
import com.rosino.cm.effi.layer.client.wecom.WecomMsgClientService;
import com.rosino.cm.effi.layer.dal.config.WorkloadsRuleProperties;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.AttendanceRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserStatisticsSliceDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.AttendanceRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserStatisticsSliceMapper;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-17 14:27
 * @Description：
 */
@Slf4j
@Component
public class WorkLoadsRuleJob {

    @Autowired
    private WecomMsgClientService wecomMsgClientService;

    @Autowired
    private UserStatisticsSliceMapper userStatisticsSliceMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WorkloadsRuleProperties workloadsRuleProperties;

    @Autowired
    private InfraHolidayClientService infraHolidayClientService;

    @Autowired
    private AttendanceRecordMapper attendanceRecordMapper;

    @XxlJob("workloadsRuleJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始初始化工时提醒<<<<<");
        log.info(">>>>>开始初始化工时提醒<<<<<---{}", new Date());

        String param = XxlJobHelper.getJobParam(); // 获取参数
        try {
            LocalDateTime today = LocalDateTime.now();
            if (infraHolidayClientService.isWorkday(today)) {
                LocalDateTime yesterday = infraHolidayClientService.getPreviousWorkday(today).atStartOfDay();
                // 根据 部门 加 岗位进行判断
                List<UserDO> userDOList = userMapper.selectBuyDeptFilterUser(workloadsRuleProperties.getDeptId(), workloadsRuleProperties.getUnStaticUserIds());
                /* userService.syncUserInfo();*/
                for (UserDO userDO : userDOList) {
                    // 判断填写工时和考勤工时
                    UserStatisticsSliceDO userStatisticsSliceDO = userStatisticsSliceMapper.selectByUserIdAndDate(userDO.getUserCode(), yesterday);
                    AttendanceRecordDO recordDO = attendanceRecordMapper.selectByUserIdAndDate(userDO.getUserCode(), yesterday.toLocalDate());
                    //没有考勤记录不提醒
                    if (recordDO == null || userStatisticsSliceDO == null) {
                        continue;
                    }
                    //如果填写工时小于0，则提醒
                    if (userStatisticsSliceDO != null && userStatisticsSliceDO.getDuration().compareTo(BigDecimal.ZERO) <= 0) {
                        String content = "# 工时填报提醒 \n>" +
                                userDO.getUserName() + "您好，" +
                                "您尚未填写昨日（" + yesterday.format((DateTimeFormatter.ofPattern("yyyy-MM-dd"))) + "）的工时信息，请及时完成填报。\n>" +
                                "**填报要求：** \n> " +
                                "1.请准确记录各项目耗时\n>  " +
                                "2.详细描述工作内容\n> " +
                                "<font color=\"warning\">确保在今日12:00前完成提交</font> \n> " +
                                "[立即填报工时](" + workloadsRuleProperties.getUrl() + ") <font color=\"comment\">（PC端打开）</font> \n> " +
                                "逾期未填报将影响研效数据统计，感谢您的配合";
                        WecomMarkDownMsgReqDTO wecomMarkDownMsgReqDTO = new WecomMarkDownMsgReqDTO();
                        wecomMarkDownMsgReqDTO.setClient(ThirdClientEnum.EFFI.getClientId());
                        wecomMarkDownMsgReqDTO.setToUser(userDO.getOneId());
                        wecomMarkDownMsgReqDTO.setContent(content);
                        wecomMsgClientService.sendMarkDownMsg(wecomMarkDownMsgReqDTO);
                    }
                    if (userStatisticsSliceDO != null && recordDO.getActualDuration() != null && recordDO.getActualDuration().compareTo(userStatisticsSliceDO.getDuration()) < 0) {
                        String content = "# 工时填报提醒 \n>" +
                                userDO.getUserName() + "您好，" +
                                "您昨日（" + yesterday.format((DateTimeFormatter.ofPattern("yyyy-MM-dd"))) + "）填写的工时时长超出考勤时长，请及时修改。\n>" +
                                "**填写要求：** \n> " +
                                "1.请准确填写各项目耗时\n>  " +
                                "2.详细描述工作内容\n> " +
                                "<font color=\"warning\">确保在今日12:00前完成修改</font> \n> " +
                                "[立即填报工时](" + workloadsRuleProperties.getUrl() + ") <font color=\"comment\">（PC端打开）</font> \n> " +
                                "错误填报将影响研效数据统计，感谢您的配合";
                        WecomMarkDownMsgReqDTO wecomMarkDownMsgReqDTO = new WecomMarkDownMsgReqDTO();
                        wecomMarkDownMsgReqDTO.setClient(ThirdClientEnum.EFFI.getClientId());
                        wecomMarkDownMsgReqDTO.setToUser(userDO.getOneId());
                        wecomMarkDownMsgReqDTO.setContent(content);
                        wecomMsgClientService.sendMarkDownMsg(wecomMarkDownMsgReqDTO);
                    }
                }

            }


            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束更新工时提醒<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束更新工时提醒<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("工时提醒跑批任务异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }


    }
}
