package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 14:42
 * @Description：OA出差数据实体
 */
@Data
@TableName("t_cmel_oa_trip")
@KeySequence("t_cmel_oa_trip_id_seq")
public class OATripDO {

    @TableId
    private Long id;

    // A列-流程实例流水号
    private String processInstanceNo;

    // B列-出差开始日期
    private String tripStartDate;

    // C列-出差结束日期
    private String tripEndDate;

    // D列-申请日期
    private String applyDate;

    // E列-出发日期
    private String startDate;

    // F列-结束日期
    private String endDate;

    // G列-出发地名称
    private String departure;

    // H列-目的地名称
    private String destination;

    //出发地经纬度
    private String departureLongitude;

    //目的地经纬度
    private String destinationLongitude;

    //两地距离
    private Double distance;

    // P列-用户ID(OneID)
    private String oneId;

}
