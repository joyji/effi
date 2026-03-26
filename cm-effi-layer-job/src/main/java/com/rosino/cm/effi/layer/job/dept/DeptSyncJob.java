package com.rosino.cm.effi.layer.job.dept;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.rosino.biz.mit.bus.common.dto.SyncDeptReqDTO;
import com.rosino.biz.mit.framework.common.enums.CommonStatusEnum;
import com.rosino.biz.mit.system.common.dto.dept.DeptRespDTO;
import com.rosino.cm.effi.layer.client.bus.BusOrgClientService;
import com.rosino.cm.effi.layer.client.system.SystemDeptClientService;
import com.rosino.cm.effi.layer.dal.config.DeptRuleProperties;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyDeptDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.DepartDO;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyDeptMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.DeptMapper;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-29 13:42
 * @Description：
 */
@Slf4j
@Component
public class DeptSyncJob {

    @Autowired
    private SystemDeptClientService deptClientService;

    @Autowired
    private DeptRuleProperties deptRuleProperties;

    @Autowired
    private FyDeptMapper fyDeptMapper;
    
    @Autowired
    private DeptMapper deptMapper; 

    @Autowired
    private BusOrgClientService busOrgClientService;

    @XxlJob("deptSyncJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始初始化部门数据<<<<<");
        log.info(">>>>>开始初始化部门数据<<<<<---{}", new Date());

        /*String param = XxlJobHelper.getJobParam(); // 获取参数
       log.info("项目参数：{}", param);*/
        try {
           /* List<DeptRespDTO> childDeptList = deptClientService.getChildDeptList(deptRuleProperties.getParentId());
            DeptRespDTO dept = deptClientService.getDept(deptRuleProperties.getParentId());
            dept.setParentId(null);
            childDeptList.add(dept);
            for (DeptRespDTO deptRespDTO : childDeptList) {
                generateFyDept(deptRespDTO);
            }*/

            List<SyncDeptReqDTO> allOrgList = busOrgClientService.getAllOrgList();
            if(CollectionUtil.isNotEmpty(allOrgList)){
                //先删除所有部门
                batchUpdateDept(allOrgList);
            }

            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束更新部门数据<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束更新部门数据<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("项目同步异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }


    }

    @Transactional
    protected void batchUpdateDept(List<SyncDeptReqDTO> allOrgList) {
        deptMapper.deleteAllDept();
        log.info(">>>>>开始更新部门信息<<<<<,部门名称");
        for (SyncDeptReqDTO dto : allOrgList){
            DepartDO dept = new DepartDO();
            dept.setId(Long.valueOf(dto.getOrgId()));
            dept.setName(dto.getOrgName());
            dept.setParentId(Long.valueOf(dto.getParentId()));
            dept.setSort(Integer.valueOf(dto.getSortCode()));
            dept.setLeaderUserId(StringUtils.isNotBlank(dto.getLeaderUserId()) ? Long.valueOf(dto.getLeaderUserId()) : null);//存用户的oneId
            dept.setStatus(dto.getStatus() == 1 ? CommonStatusEnum.ENABLE.getStatus() : CommonStatusEnum.DISABLE.getStatus());

            dept.setFullName(dto.getFullName());
            dept.setParentCode(dto.getParentCode());
            dept.setOrgCode(dto.getOrgCode());
            dept.setCreator("system");
            dept.setUpdater("system");
            deptMapper.insertOrUpdate(dept);
        }
        log.info(">>>>>结束更新部门信息<<<<<");
    }

    private void generateFyDept(DeptRespDTO deptRespDTO) {
        FyDeptDO deptDO = new FyDeptDO();
        deptDO.setFcOrgId(deptRespDTO.getId().toString());
        deptDO.setFcOriUuid(UUID.randomUUID().toString());
        deptDO.setFcCreateTime(new Date());
        deptDO.setFcUpdateTime(new Date());
        deptDO.setFcDeleted(0);
        deptDO.setId(deptRespDTO.getId().toString());
        deptDO.setName(deptRespDTO.getName());
        deptDO.setStatus(deptRespDTO.getStatus().toString());
        //deptDO.setLevel(deptRespDTO);
        if (deptRespDTO.getParentId()!= null){
            deptDO.setParentId(deptRespDTO.getParentId().toString());
        }
        //deptDO.setParentName(deptRespDTO.getParentName());
        // deptDO.setUpdateTime(deptDO);
        FyDeptDO dbData = fyDeptMapper.selectByDeptId(deptDO.getId());
        if (dbData != null) {
            deptDO.setFcOrgId(dbData.getFcOrgId());
            deptDO.setFcOriUuid(dbData.getFcOriUuid());
            deptDO.setFcCreateTime(dbData.getFcCreateTime());
            UpdateWrapper<FyDeptDO> updateWrapper = new UpdateWrapper<FyDeptDO>()
                    .eq("id", deptDO.getId());
            fyDeptMapper.update(deptDO, updateWrapper);
        } else {
            fyDeptMapper.insert(deptDO);
        }
    }
}
