package com.rosino.cm.effi.layer.service.heima;

import com.rosino.cm.effi.layer.common.vo.heima.PageTrackReqVO;

/**
 * 页面埋点 Service 接口
 */
public interface PageTrackService {

    /**
     * 上报页面访问数据
     *
     * @param reqVO 上报数据
     */
    void trackPage(PageTrackReqVO reqVO);
}
