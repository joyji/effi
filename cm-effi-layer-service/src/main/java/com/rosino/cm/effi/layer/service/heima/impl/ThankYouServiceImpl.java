package com.rosino.cm.effi.layer.service.heima.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.vo.heima.ThankYouCreateReqVO;
import com.rosino.cm.effi.layer.common.vo.heima.ThankYouRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.ThankYouDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.ThankYouMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.heima.ThankYouService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Validated
@Slf4j
@AllArgsConstructor
public class ThankYouServiceImpl implements ThankYouService {

    final private ThankYouMapper thankYouMapper;

    final private UserMapper userMapper;

    @Override
    public Long createThankYou(ThankYouCreateReqVO reqVO) {
        ThankYouDO thankYouDO = new ThankYouDO();
        BeanUtils.copyProperties(reqVO, thankYouDO);
        List<UserDO> users = userMapper.selectList(new LambdaQueryWrapper<UserDO>()
                .in(UserDO::getOneId, Arrays.asList(reqVO.getSenderOneId(), reqVO.getReceiverOneId()))
        );
        Assert.isTrue(users.stream().anyMatch(x -> StringUtils.equals(x.getOneId(), reqVO.getReceiverOneId())), "接收人不存在，请核对！");
        Assert.isTrue(users.stream().anyMatch(x -> StringUtils.equals(x.getOneId(), reqVO.getSenderOneId())), "发送人不存在，请核对！");
        thankYouDO.setSenderName(users.stream().filter(x -> StringUtils.equals(x.getOneId(), reqVO.getSenderOneId())).findFirst().get().getUserName());
        thankYouDO.setReceiverName(users.stream().filter(x -> StringUtils.equals(x.getOneId(), reqVO.getReceiverOneId())).findFirst().get().getUserName());
        // 处理标签 JSON 转换
        if (CollUtil.isNotEmpty(reqVO.getTags())) {
            thankYouDO.setTags(JSONUtil.toJsonStr(reqVO.getTags()));
        }
        thankYouMapper.insert(thankYouDO);
        return thankYouDO.getId();
    }

    @Override
    public List<ThankYouRespVO> getReceivedThankYouPage(String receiverOneId) {
        return thankYouMapper.selectList(new LambdaQueryWrapper<ThankYouDO>()
                .eq(ThankYouDO::getReceiverOneId, receiverOneId)
                .orderByDesc(ThankYouDO::getCreateTime))
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    @Override
    public List<ThankYouRespVO> getSentThankYouPage(String senderOneId) {
        return thankYouMapper.selectList( new LambdaQueryWrapper<ThankYouDO>()
                .eq(ThankYouDO::getSenderOneId, senderOneId)
                .orderByDesc(ThankYouDO::getCreateTime))
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private PageResult<ThankYouRespVO> convertToRespVO(PageResult<ThankYouDO> pageResult) {
        List<ThankYouRespVO> list = pageResult.getList().stream().map(this::convert).collect(Collectors.toList());
        return new PageResult<>(list, pageResult.getTotal());
    }

    private ThankYouRespVO convert(ThankYouDO entity) {
        ThankYouRespVO respVO = new ThankYouRespVO();
        BeanUtils.copyProperties(entity, respVO);
        if (StrUtil.isNotBlank(entity.getTags())) {
            try {
                respVO.setTags(JSONUtil.toList(entity.getTags(), String.class));
            } catch (Exception e) {
                log.warn("Parsing tags failed for id: {}", entity.getId());
            }
        }
        return respVO;
    }
}
