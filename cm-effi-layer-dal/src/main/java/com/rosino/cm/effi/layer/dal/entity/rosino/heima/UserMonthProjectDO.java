package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 10:45
 * @Description：
 */
@Data
@TableName("t_cmel_user_month_record")
@KeySequence("t_cmel_user_month_record_id_seq")
public class UserMonthProjectDO {

    @TableId
    private Long id;

    private String oneId;

    //月份 2025 - 06
    private String month;

    private int xwProject;

    private int xwContract;

    private int elProject;

    private int elContract;
}
