package com.rosino.cm.effi.layer.service.heima;

import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.biz.mit.framework.common.pojo.PageParam;
import com.rosino.cm.effi.layer.common.vo.heima.ThankYouCreateReqVO;
import com.rosino.cm.effi.layer.common.vo.heima.ThankYouRespVO;

import java.util.List;

public interface ThankYouService {
    /**
     * 创建感谢留言
     * @param reqVO 请求对象
     * @return ID
     */
    Long createThankYou(ThankYouCreateReqVO reqVO);

    /**
     * 获取我收到的感谢
     * @param receiverOneId 接收人OneID
     * @return 分页结果
     */
    List<ThankYouRespVO> getReceivedThankYouPage(String receiverOneId);

    /**
     * 获取我发出的感谢
     * @param senderOneId 发送人OneID
     * @return 分页结果
     */
    List<ThankYouRespVO> getSentThankYouPage(String senderOneId);
}
