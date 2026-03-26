package com.rosino.cm.effi.layer.service.user;

import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageRespVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentUpdateReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserSimpleRespVO;
import com.rosino.cm.effi.layer.common.vo.user.DeptSimpleRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.EnumDictDO;

import java.util.List;

/**
 * 人员考核 Service 接口
 *
 * @author qoder
 * @since 2026-03-17
 */
public interface UserAssessmentService {

    /**
     * 获取人员考核分页列表
     *
     * @param reqVO 查询条件
     * @return 分页结果
     */
    PageResult<UserAssessmentPageRespVO> getAssessmentPage(UserAssessmentPageReqVO reqVO);

    /**
     * 更新人员考核信息（职能、评分负责人、负责人编号）
     *
     * @param reqVO 更新参数
     */
    void updateAssessment(UserAssessmentUpdateReqVO reqVO);

    /**
     * 获取信息部下所有正式员工列表
     *
     * @return 正式员工列表
     */
    List<UserSimpleRespVO> getFormalEmployeeList();

    /**
     * 获取信息部下所有科室列表
     *
     * @return 科室列表
     */
    List<DeptSimpleRespVO> getDeptList();

    /**
     * 获取职责（job_function）字典列表
     *
     * @return 字典项列表
     */
    List<EnumDictDO> getJobFunctionDictList();
}
