package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 10:29
 * @Description：
 */
@Data
@TableName("t_cmel_user_code_record")
@KeySequence("t_cmel_user_code_record_id_seq")
public class UserCodeRecordDO {

    @TableId
    private Long id;

    private String oneId;

    private LocalDateTime recordTime;
}
