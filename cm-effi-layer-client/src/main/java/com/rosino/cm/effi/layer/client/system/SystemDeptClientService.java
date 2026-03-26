package com.rosino.cm.effi.layer.client.system;

import com.rosino.biz.mit.system.common.dto.dept.DeptRespDTO;

import java.util.List;

public interface SystemDeptClientService {
    List<DeptRespDTO> getChildDeptList(Long id);

    DeptRespDTO getDept(Long id);
}
