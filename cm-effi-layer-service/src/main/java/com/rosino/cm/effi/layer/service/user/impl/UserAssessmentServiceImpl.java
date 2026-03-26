package com.rosino.cm.effi.layer.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageRespVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentUpdateReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserSimpleRespVO;
import com.rosino.cm.effi.layer.common.vo.user.DeptSimpleRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.EnumDictDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.EnumDictMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.user.UserAssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.rosino.biz.mit.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rosino.cm.effi.layer.common.constants.ErrorCodeConstants.USER_NOT_EXISTS;

/**
 * 人员考核 Service 实现类
 *
 * @author qoder
 * @since 2026-03-17
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserAssessmentServiceImpl implements UserAssessmentService {

    private final UserMapper userMapper;
    private final EnumDictMapper enumDictMapper;

    @Override
    public PageResult<UserAssessmentPageRespVO> getAssessmentPage(UserAssessmentPageReqVO reqVO) {
        // 构建分页参数
        IPage<UserAssessmentPageRespVO> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        
        // 执行分页查询
        IPage<UserAssessmentPageRespVO> result = userMapper.selectAssessmentPage(page, reqVO);
        
        // 转换为 PageResult
        return new PageResult<>(result.getRecords(), result.getTotal());
    }

    @Override
    public void updateAssessment(UserAssessmentUpdateReqVO reqVO) {
        // 1. 校验用户是否存在
        UserDO user = userMapper.selectById(reqVO.getId());
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        
        // 2. 更新字段
        UserDO updateUser = new UserDO();
        updateUser.setId(reqVO.getId());
        updateUser.setJobFunction(reqVO.getJobFunction());
        updateUser.setScorerName(reqVO.getScorerName());
        updateUser.setScorerCode(reqVO.getScorerCode());
        
        userMapper.updateById(updateUser);
    }

    @Override
    public List<UserSimpleRespVO> getFormalEmployeeList() {
        return userMapper.selectFormalEmployeeList();
    }

    @Override
    public List<DeptSimpleRespVO> getDeptList() {
        return userMapper.selectDeptListByParentCode();
    }

    @Override
    public List<EnumDictDO> getJobFunctionDictList() {
        return enumDictMapper.selectList(
                new LambdaQueryWrapper<EnumDictDO>()
                        .eq(EnumDictDO::getDictType, "job_function")
                        .eq(EnumDictDO::getDeleted, 0)
                        .orderByAsc(EnumDictDO::getSortNum));
    }
}
