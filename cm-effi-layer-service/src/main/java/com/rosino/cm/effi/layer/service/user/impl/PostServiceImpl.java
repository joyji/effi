package com.rosino.cm.effi.layer.service.user.impl;

import com.rosino.biz.mit.bus.common.dto.SyncDeptReqDTO;
import com.rosino.biz.mit.bus.common.dto.SyncPostReqDTO;
import com.rosino.biz.mit.framework.common.enums.CommonStatusEnum;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.PostDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.PostMapper;
import com.rosino.cm.effi.layer.service.user.PostService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-06 11:15
 * @Description：
 */
@Service
@Slf4j
public class PostServiceImpl implements PostService {

    @Resource
    private PostMapper postMapper;


    @Override
    public Integer saveOrUpdatePost(SyncPostReqDTO syncPostDTO) {
        PostDO post =  getPost(syncPostDTO);
        //根据Id查询岗位信息
        PostDO postDO =  postMapper.selectById(post.getId());
        //岗位信息存在更新不存在新增
        if(postDO !=null ){
            return postMapper.updateById(post);
        }else {
            return postMapper.insert(post);
        }
    }

    private static PostDO getPost(SyncPostReqDTO syncPostDTO) {
        PostDO postDO = new PostDO();
        postDO.setId(Long.valueOf(syncPostDTO.getJobId()));
        postDO.setName(syncPostDTO.getJobName());
        postDO.setCode(syncPostDTO.getJobCode());
        postDO.setSort(Integer.valueOf(syncPostDTO.getSortCode()));
        postDO.setStatus(syncPostDTO.getJobStatus()==1? CommonStatusEnum.ENABLE.getStatus():CommonStatusEnum.DISABLE.getStatus());
        postDO.setRemark(syncPostDTO.getRemark());
        postDO.setCreator("system");
        postDO.setUpdater("system");
        List<SyncDeptReqDTO> orgs = syncPostDTO.getOrgs();
        if(CollectionUtils.isNotEmpty(orgs)){
            if (StringUtils.isNotBlank(orgs.get(0).getOrgId())){
                postDO.setDeptId(Long.valueOf(orgs.get(0).getOrgId()));
            }
            postDO.setNamePath(orgs.get(0).getFullName());
            String deptPath = orgs.stream()
                    .map(SyncDeptReqDTO::getFullName)
                    .filter(org.apache.commons.lang3.StringUtils::isNotBlank)
                    .collect(Collectors.joining(","));
            String deptId = orgs.stream()
                    .map(SyncDeptReqDTO::getOrgId)
                    .filter(org.apache.commons.lang3.StringUtils::isNotBlank)
                    .collect(Collectors.joining(","));
            postDO.setDeptIds(deptId);
            postDO.setDeptNames(deptPath);

        }
        return postDO;
    }
}
