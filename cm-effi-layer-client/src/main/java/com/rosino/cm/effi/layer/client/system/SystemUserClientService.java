package com.rosino.cm.effi.layer.client.system;

import com.rosino.biz.mit.system.common.dto.user.AdminUserRespDTO;

import java.util.List;

public interface SystemUserClientService {
    List<AdminUserRespDTO> getUserList(List<Long> ids);
}
