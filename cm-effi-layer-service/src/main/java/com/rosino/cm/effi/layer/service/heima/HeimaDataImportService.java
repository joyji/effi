package com.rosino.cm.effi.layer.service.heima;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: 黑马大赛数据导入服务
 */
public interface HeimaDataImportService {


    String importQywxData(MultipartFile file);

    String importCrmData(MultipartFile file);

    String importDevopsData(MultipartFile file);

    String importXwData(MultipartFile file);

    /**
     * 导入OA出差数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaTripData(MultipartFile file);

    /**
     * 导入OA登录数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaLoginData(MultipartFile file);

    /**
     * 导入OA打卡记录数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaRecordData(MultipartFile file);

    /**
     * 导入OA发起流程数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaApplyData(MultipartFile file);

    /**
     * 导入OA流程节点数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaProcessNodeData(MultipartFile file);

    /**
     * 导入邮件数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaMailData(MultipartFile file);

    /**
     * 导入Eleasing数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importEleasingData(MultipartFile file);

    String importJZApproveData(MultipartFile file);

    String importJZProcessData(MultipartFile file);

    String importBLOaTripData(MultipartFile file);

    String importBLOaRecordData(MultipartFile file);

    /**
     * 导入保理流程节点数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importBLProcessNodeData(MultipartFile file);

    /**
     * 导入OA出差次数数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOaTripCountData(MultipartFile file);

    /**
     * 导入企微聊天人数数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importQywxChatCountData(MultipartFile file);

    /**
     * 导入DevOps系统数数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importDevopsSystemCountData(MultipartFile file);

    /**
     * 导入用户入组日期数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importUserJoinGroupDateData(MultipartFile file);

    /**
     * 导入外包人员考勤数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importOutsourceAttendanceData(MultipartFile file);

    /**
     * 导入DevOpsID数据
     * @param file Excel文件
     * @return 导入结果
     */
    String importDevopsIdData(MultipartFile file);
}
