package com.sqx.app.base.index.service;

import com.sqx.app.base.index.domain.vo.MyDataVo;

/**
 * 我的页统计服务
 */
public interface MyDataService {

    MyDataVo getMyData(Long userId);
}
