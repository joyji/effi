package com.rosino.cm.effi.layer.service.user;

import com.rosino.biz.mit.bus.common.dto.SyncPostReqDTO;

public interface PostService {
    Integer saveOrUpdatePost(SyncPostReqDTO syncPostDTO);
}
