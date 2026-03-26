package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageRespVO;
import com.rosino.cm.effi.layer.common.vo.user.UserSimpleRespVO;
import com.rosino.cm.effi.layer.common.vo.user.DeptSimpleRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 用户信息表 Mapper 接口
 * </p>
 *
 * @author 彭雪剑
 * @since 2025-08-05
 */
@Mapper
public interface UserMapper extends BaseMapper<UserDO> {
    default List<UserDO> selectBuyDeptFilterUser(List<Long> deptId, List<String> unStaticUserIds){
        return selectList(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getStatus, 0)
                .in(UserDO::getDeptId, deptId)
                .notIn(UserDO::getUserCode, unStaticUserIds));
    }

    default  List<UserDO> selectListByDeptId(List<Long> deptId){
        return selectList(new LambdaQueryWrapper<UserDO>()
                .in(UserDO::getDeptId, deptId));
    }

    default UserDO selectByOneId(Long oneId){
        return selectOne(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getOneId, oneId.toString()));
    }

    default UserDO selectByMobile(String mobile){
        return selectOne(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getMobile, mobile));
    }

    default UserDO selectByWorkNo(String workNo){
        return selectOne(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getWorkNo, workNo));
    }

    /**
     * 根据姓名和部门全名模糊匹配查询用户
     * @param userName 用户姓名
     * @param deptFullName 部门全名(用于like查询)
     * @return 匹配的用户列表
     */
    @Select("SELECT u.* FROM t_cmel_user u " +
            "INNER JOIN t_cmel_dept d ON u.dept_id = d.id " +
            "WHERE u.user_name = #{userName} " +
            "AND d.full_name LIKE CONCAT('%', #{deptFullName}, '%')")
    List<UserDO> selectByNameAndDeptFullName(@Param("userName") String userName, 
                                              @Param("deptFullName") String deptFullName);

    /**
     * 根据部门全名模糊匹配查询该部门下的所有用户
     * @param deptFullName 部门全名(用于like查询)
     * @return 匹配的用户列表
     */
    @Select("SELECT u.* FROM t_cmel_user u " +
            "INNER JOIN t_cmel_dept d ON u.dept_id = d.id " +
            "WHERE d.full_name LIKE CONCAT('%', #{deptFullName}, '%') " +
            "AND u.status=0")
    List<UserDO> selectByDeptFullName(@Param("deptFullName") String deptFullName);

    default List<UserDO> selectByName(String userName){
        return selectList(new LambdaQueryWrapper<UserDO>()
                .like(UserDO::getUserName, userName));
    }

    /**
     * 人员考核分页查询
     * @param page 分页参数
     * @param reqVO 查询条件
     * @return 分页结果
     */
    IPage<UserAssessmentPageRespVO> selectAssessmentPage(IPage<?> page, @Param("reqVO") UserAssessmentPageReqVO reqVO);

    /**
     * 获取信息部下所有正式员工列表
     * @return 正式员工列表
     */
    List<UserSimpleRespVO> selectFormalEmployeeList();

    /**
     * 获取信息部下所有科室列表
     * @return 科室列表
     */
    List<DeptSimpleRespVO> selectDeptListByParentCode();

    default UserDO selectByUserCode(String userCode) {
        return selectOne(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getUserCode, userCode)
                .last("LIMIT 1"));
    }

    /**
     * 查询所有有效的、有评分责任人的用户
     */
    default List<UserDO> selectActiveScorable() {
        return selectList(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getStatus, 0)
                .isNotNull(UserDO::getScorerCode)
                .ne(UserDO::getScorerCode, ""));
    }

    /**
     * 查询当前管理人所管理的外包人员
     * 管理关系：parentWorkNo（组织架构上级）或 scorerCode（带教导师）
     * @param workNo 管理人工号
     * @return 外包人员列表
     */
    default List<UserDO> selectOutsourceByManager(String workNo) {
        return selectList(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getStatus, 0)
                .eq(UserDO::getUserType, "人力外包")
                .and(w -> w
                        .eq(UserDO::getParentWorkNo, workNo)
                        .or()
                        .eq(UserDO::getScorerCode, workNo)
                ));
    }
}
