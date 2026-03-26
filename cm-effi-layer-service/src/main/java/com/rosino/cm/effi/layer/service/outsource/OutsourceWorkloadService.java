package com.rosino.cm.effi.layer.service.outsource;

import com.rosino.cm.effi.layer.common.vo.outsource.OutsourceWorkloadReqVO;
import com.rosino.cm.effi.layer.common.vo.outsource.OutsourceWorkloadRespVO;

import java.util.List;

/**
 * 外包人员工作量统计 Service
 */
public interface OutsourceWorkloadService {

    /**
     * 查询当前用户所管理的外包人员工作量统计
     * @param reqVO 查询条件（时间范围）
     * @return 外包人员工作量列表
     */
    List<OutsourceWorkloadRespVO> getOutsourceWorkload(OutsourceWorkloadReqVO reqVO);
}
