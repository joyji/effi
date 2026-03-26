package com.rosino.cm.effi.layer.service.heima;

import com.rosino.cm.effi.layer.common.vo.heima.HMReportRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.LeaderReportDO;

public interface HeimaDataService {

    /**
     * 获取封装后的年度账单报文数据
     * @param oneId 用户唯一标识
     * @return 年度账单报文
     */
    HMReportRespVO getReportData(String oneId);

    /**
     * 获取领导层专属报表文案
     * @param oneId 用户唯一识别OneID
     * @return 领导报表实体
     */
    LeaderReportDO getLeaderReport(String oneId);

    /**
     * 保存或更新领导层报表文案 (依据 oneId 验重)
     * @param leaderReport 领导报表实体
     */
    void saveOrUpdateLeaderReport(LeaderReportDO leaderReport);

    /**
     * 初始化全量用户的报表缓存 (基础资料 + AI寄语)
     * @return 成功初始化的用户数量
     */
    int initReportCache();
}
