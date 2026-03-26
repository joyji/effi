package com.rosino.cm.effi.layer.client.system.impl;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.system.common.dto.dept.DeptRespDTO;
import com.rosino.biz.mit.system.facade.api.dept.DeptApi;
import com.rosino.cm.effi.layer.client.system.SystemDeptClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-29 13:44
 * @Description：
 */
@Service
@Slf4j
public class SystemDeptClientServiceImpl implements SystemDeptClientService {

    @Autowired
    private DeptApi deptApi;

    @Override
    public List<DeptRespDTO> getChildDeptList(Long id) {
        try {
            CommonResult<List<DeptRespDTO>> childDeptList = deptApi.getChildDeptList(id);
            return childDeptList.getData();
        } catch (Exception e) {
            log.error("获取部门列表失败", e);
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public DeptRespDTO getDept(Long id) {
        try {
            CommonResult<DeptRespDTO> result = deptApi.getDept(id);
            return result.getData();
        } catch (Exception e) {
            log.error("获取部门详情失败", e);
            throw new RuntimeException(e.getMessage());
        }
    }
}
