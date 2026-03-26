package com.rosino.cm.effi.layer.controller.app.heima;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.infra.common.vo.file.FileUploadReqVO;
import com.rosino.cm.effi.layer.service.heima.HeimaDataImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: 黑马大赛数据导入控制器
 */
@Tag(name = "【黑马大赛数据导入】")
@Slf4j
@RestController
@RequestMapping("/layer/heima")
@PermitAll
public class HeimaDataImportController {

    @Autowired
    private HeimaDataImportService heimaDataImportService;

    /**
     * 导入企微数据
     * 文件: AI-黑马大赛基础数据-企微数据.xlsx
     */
    @Operation(summary = "导入企微数据")
    @PostMapping("/import/qywx")
    @PermitAll
    public CommonResult<String> importQywxData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importQywxData(file);
        return success(result);
    }

    /**
     * 导入企微数据
     * 文件: AI-黑马大赛基础数据-新小微数据.xlsx
     */
    @Operation(summary = "导入新小微数据")
    @PostMapping("/import/xw")
    @PermitAll
    public CommonResult<String> importXwData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importXwData(file);
        return success(result);
    }

    /**
     * 导入CRM数据
     * 文件: AI-黑马大赛基础数据-CRM数据.xlsx
     */
/*    @Operation(summary = "导入CRM数据")
    @PostMapping("/import/crm")
    @Parameter(name = "file", description = "CRM Excel文件", required = true)
    public CommonResult<String> importCrmData(@RequestParam("file") MultipartFile file) {
        String result = heimaDataImportService.importCrmData(file);
        return success(result);
    }*/

    /**
     * 导入DevOps数据（含代码提交记录）
     * 文件: AI-黑马大赛基础数据-devops数据.xlsx
     */
    @Operation(summary = "导入DevOps数据")
    @PostMapping("/import/devops")
    @PermitAll
    public CommonResult<String> importDevopsData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importDevopsData(file);
        return success(result);
    }

    /**
     * 导入OA出差数据
     * 文件: AI-黑马大赛基础数据-OA-出差数据.xlsx
     */
    @Operation(summary = "导入保理OA出差数据")
    @PostMapping("/import/BLoa-trip")
    @PermitAll
    public CommonResult<String> importBLOaTripData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importBLOaTripData(file);
        return success(result);
    }

    /**
     * 导入OA出差数据
     * 文件: AI-黑马大赛基础数据-OA-出差数据.xlsx
     */
    @Operation(summary = "导入OA出差数据")
    @PostMapping("/import/oa-trip")
    @PermitAll
    public CommonResult<String> importOaTripData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOaTripData(file);
        return success(result);
    }

    /**
     * 导入登录数据
     * 文件: AI-黑马大赛基础数据-用户登录系统数据.xlsx
     */
    @Operation(summary = "导入OA登录数据")
    @PostMapping("/import/oa-login")
    @PermitAll
    public CommonResult<String> importOaLoginData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOaLoginData(file);
        return success(result);
    }

    /**
     * 导入OA打卡记录数据
     * 文件: AI-黑马大赛基础数据-OA-打卡数据.xlsx
     */
    @Operation(summary = "导入OA打卡记录数据")
    @PostMapping("/import/oa-record")
    @PermitAll
    public CommonResult<String> importOaRecordData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOaRecordData(file);
        return success(result);
    }

    /**
     * 导入保理OA打卡记录数据
     * 文件: AI-黑马大赛基础数据-OA-打卡数据.xlsx
     */
    @Operation(summary = "导入OA打卡记录数据")
    @PostMapping("/import/BLoa-record")
    @PermitAll
    public CommonResult<String> importBLOaRecordData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importBLOaRecordData(file);
        return success(result);
    }

    /**
     * 导入OA流程节点数据
     * 文件: AI-黑马大赛基础数据-OA-流程节点数据.xlsx
     */
    @Operation(summary = "导入OA流程节点数据")
    @PostMapping("/import/oa-process-node")
    @PermitAll
    public CommonResult<String> importOaProcessNodeData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOaProcessNodeData(file);
        return success(result);
    }

    /**
     * 导入邮件数据
     * 文件: AI-黑马大赛基础数据-邮件数据.xlsx
     */

    @Operation(summary = "导入邮件数据")
    @PostMapping("/import/oa-mail")
    @PermitAll
    public CommonResult<String> importOaMailData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOaMailData(file);
        return success(result);
    }


    /**
     * 导入Eleasing数据
     * 文件: AI-黑马大赛基础数据-Eleasing数据.xlsx
     */
    @Operation(summary = "导入Eleasing数据")
    @PostMapping("/import/eleasing")
    @PermitAll
    public CommonResult<String> importEleasingData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importEleasingData(file);
        return success(result);
    }


    //经租系统导入
    @Operation(summary = "导入经租系统审批数据")
    @PostMapping("/import/jz-approve")
    @PermitAll
    public CommonResult<String> importJZApproveData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importJZApproveData(file);
        return success(result);
    }


    @Operation(summary = "导入经租系统流程数据")
    @PostMapping("/import/jz-process")
    @PermitAll
    public CommonResult<String> importJZProcessData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importJZProcessData(file);
        return success(result);
    }

    /**
     * 导入保理流程节点数据
     * 文件: 保理流程节点数据.xlsx
     */
    @Operation(summary = "导入保理流程节点数据")
    @PostMapping("/import/bl-process-node")
    @PermitAll
    public CommonResult<String> importBLProcessNodeData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importBLProcessNodeData(file);
        return success(result);
    }

    /**
     * 导入OA出差次数数据
     * 文件: OA出差次数.xlsx
     */
    @Operation(summary = "导入OA出差次数数据")
    @PostMapping("/import/oa-trip-count")
    @PermitAll
    public CommonResult<String> importOaTripCountData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOaTripCountData(file);
        return success(result);
    }

    /**
     * 导入企微聊天人数数据
     * 文件: 企微聊天人数.xlsx
     */
   /* @Operation(summary = "导入企微聊天人数数据")
    @PostMapping("/import/qywx-chat-count")
    @PermitAll
    public CommonResult<String> importQywxChatCountData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importQywxChatCountData(file);
        return success(result);
    }*/

    /**
     * 导入DevOps系统数数据
     * 文件: DevOps系统数.xlsx
     */
    @Operation(summary = "导入DevOps系统数数据")
    @PostMapping("/import/devops-system-count")
    @PermitAll
    public CommonResult<String> importDevopsSystemCountData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importDevopsSystemCountData(file);
        return success(result);
    }

    /**
     * 导入用户入组日期数据
     * 文件: 用户入组日期.xlsx
     */
    @Operation(summary = "导入用户入组日期数据")
    @PostMapping("/import/user-join-group-date")
    @PermitAll
    public CommonResult<String> importUserJoinGroupDateData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importUserJoinGroupDateData(file);
        return success(result);
    }

    /**
     * 导入外包人员考勤数据
     * 文件: 外包人员考勤.xlsx
     */
    @Operation(summary = "导入外包人员考勤数据")
    @PostMapping("/import/outsource-attendance")
    @PermitAll
    public CommonResult<String> importOutsourceAttendanceData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importOutsourceAttendanceData(file);
        return success(result);
    }

    /**
     * 导入DevOpsID数据
     * 文件: DevOpsID.xlsx
     */
    @Operation(summary = "导入DevOpsID数据")
    @PostMapping("/import/devops-id")
    @PermitAll
    public CommonResult<String> importDevopsIdData(FileUploadReqVO uploadReqVO) {
        MultipartFile file = uploadReqVO.getFile();
        String result = heimaDataImportService.importDevopsIdData(file);
        return success(result);
    }

}
