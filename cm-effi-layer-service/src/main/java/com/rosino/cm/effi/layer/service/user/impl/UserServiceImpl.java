package com.rosino.cm.effi.layer.service.user.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.rosino.biz.mit.bus.common.dto.SyncUserReqDTO;
import com.rosino.biz.mit.bus.common.vo.OneIDUserRespVO;
import com.rosino.biz.mit.system.common.enums.common.CommonConstants;
import com.rosino.biz.mit.system.common.enums.common.SexEnum;
import com.rosino.cm.effi.layer.client.bus.impl.BusUserClientServiceImpl;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyUserDO;
import com.rosino.cm.effi.layer.dal.entity.fangyun.staff.FyUserInfoDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.DepartDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.PostDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserJobDO;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyUserInfoMapper;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyUserMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.DeptMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.PostMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserJobMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.user.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-16 17:31
 * @Description：
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private BusUserClientServiceImpl busUserClientService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FyUserMapper fyUserMapper;

    @Autowired
    private FyUserInfoMapper fyUserInfoMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserJobMapper userJobMapper;

    @Autowired
    private DeptMapper deptMapper;

    @Override
    public void syncUserInfo() {
        List<OneIDUserRespVO> userList = busUserClientService.getAllUserList();
        if (CollUtil.isNotEmpty(userList)) {
            for (OneIDUserRespVO user : userList) {
                UserDO userDO = getUserDO(user);
                //同步给方云
                FyUserDO fyUserDO = new FyUserDO();
                fyUserDO.setFcOrgId(userDO.getOneId());
                fyUserDO.setFcOriUuid(userDO.getOneId());
                fyUserDO.setFcDeleted(userDO.getStatus());

                fyUserDO.setFcCreateTime(LocalDateTime.now());
                fyUserDO.setFcUpdateTime(LocalDateTime.now());
                fyUserDO.setId(userDO.getOneId());
                if (userDO.getDeptId() != null) {
                    fyUserDO.setDeptId(userDO.getDeptId().toString());
                }
                String postIds = userDO.getPostIds();
                if (StringUtils.isNotBlank(postIds)) {
                    PostDO postDO = postMapper.selectById(Long.valueOf(postIds));
                    if (postDO != null) {
                        fyUserDO.setPosition(postDO.getName());
                    }
                }

                fyUserDO.setEmail(userDO.getEmail());
                fyUserDO.setName(userDO.getUserName());
                fyUserDO.setUserId(userDO.getUserCode());
                fyUserDO.setStatus(userDO.getStatus().toString());

                FyUserDO oldUserDO = fyUserMapper.selectByOneId(userDO.getOneId());
                if (oldUserDO != null) {
                    fyUserDO.setFcOrgId(oldUserDO.getFcOrgId());
                    fyUserDO.setFcOriUuid(oldUserDO.getFcOriUuid());
                    UpdateWrapper<FyUserDO> updateWrapper = new UpdateWrapper<FyUserDO>()
                            .eq("userId", userDO.getUserCode());
                    fyUserMapper.update(fyUserDO, updateWrapper);
                } else {
                    fyUserMapper.insert(fyUserDO);
                }
            }
        }

        //同步 t_cmel_user表
        syncUserInfoToFangYun();
    }

    @Transactional
    protected void syncUserInfoToFangYun() {
        log.info("开始同步t_cmel_user给方云");
        List<UserDO> userDOS = userMapper.selectList(null);
        List<FyUserInfoDO> fyUserInfoDOS = BeanUtil.copyToList(userDOS, FyUserInfoDO.class);
        fyUserInfoMapper.deleteAll();
        fyUserInfoMapper.insert(fyUserInfoDOS,fyUserInfoDOS.size());
        log.info("同步t_cmel_user给方云完成");
    }

    @Transactional
    protected UserDO getUserDO(OneIDUserRespVO user) {
        UserDO userDO = new UserDO();
        userDO.setUserName(user.getName());
        userDO.setUserCode(user.getUserUid());
        userDO.setEmail(user.getEmail());
        userDO.setWorkNo(user.getWorkNo());
        userDO.setParentWorkNo(user.getParentWorkNo());
        userDO.setMobile(user.getPhone());
        userDO.setOneId(user.getId());
        if (StringUtils.isBlank(user.getWecomId())) {
            userDO.setWecomId(user.getUserUid());
        } else {
            userDO.setWecomId(user.getWecomId());
        }
        userDO.setSex(user.getGender() == null ? SexEnum.UNKNOWN.getSex() : user.getGender() == 0 ? SexEnum.MALE.getSex() : SexEnum.FEMALE.getSex());
        if (user.getUserStatus() == 0) {
            userDO.setStatus(1);
        } else {
            userDO.setStatus(0);
        }

        List<SyncUserReqDTO.UserLink> jobs = user.getJobs();
        userJobMapper.deleteByUserId(Long.valueOf(user.getId()));
        if (jobs != null && !jobs.isEmpty()) {
            for (SyncUserReqDTO.UserLink link : jobs) {
                String jobType = link.getJobType();
                if (Objects.equals(CommonConstants.JOB_TYPE_1, jobType)) {
                    userDO.setDeptId(Long.valueOf(link.getOrgId()));
                    userDO.setPostIds(link.getJobId());
                    DepartDO departDO = deptMapper.selectById(Long.valueOf(link.getOrgId()));

                    if (departDO != null && StringUtils.isNotBlank(departDO.getFullName())) {
                        if (departDO.getFullName().contains("/国耀融汇/国耀融汇融资租赁有限公司")) {
                            String[] split = departDO.getFullName().split("/");
                            ///国耀融汇/国耀融汇融资租赁有限公司/信息部
                            userDO.setDepartmentName(split[3]);
                        } else {
                            // 	/国耀融汇/国药融汇（上海）商业保理有限公司/经营班子
                            String[] split = departDO.getFullName().split("/");
                            int length = split.length;
                            if (length < 3) {
                                userDO.setDepartmentName(split[1]);
                            } else {
                                userDO.setDepartmentName(split[2]);
                            }
                        }
                    }
                }
                UserJobDO userJobDO = new UserJobDO();
                userJobDO.setUserId(Long.valueOf(user.getId()));
                userJobDO.setPostId(Long.valueOf(link.getJobId()));
                userJobDO.setDeptId(Long.valueOf(link.getOrgId()));
                userJobDO.setType(Integer.parseInt(jobType));
                userJobMapper.insertOrUpdate(userJobDO);
            }

        }

        List<SyncUserReqDTO.UserType> userTypes = user.getUserTypes();
        if (jobs != null && !jobs.isEmpty()) {
            for (SyncUserReqDTO.UserType userType : userTypes){
                //状态 0停用，1正常
                if (Objects.equals("1", userType.getStatus())) {
                    userDO.setUserType(userType.getName());
                    break;
                }
            }
        }


        userDO.setJoinDate(user.getJoinDate());
        userDO.setLeaveDate(user.getLeaveDate());

        UserDO dbUser = userMapper.selectByOneId(Long.valueOf(user.getId()));
        if (dbUser != null) {
            userDO.setId(dbUser.getId());
        }
        userMapper.insertOrUpdate(userDO);
        return userDO;
    }
}
