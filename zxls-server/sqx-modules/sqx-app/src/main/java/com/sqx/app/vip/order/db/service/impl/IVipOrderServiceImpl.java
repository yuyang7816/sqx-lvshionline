package com.sqx.app.vip.order.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.vip.order.db.mapper.VipOrderMapper;
import com.sqx.app.vip.order.db.service.IVipOrderService;
import com.sqx.app.vip.order.domain.entity.VipOrder;
import org.springframework.stereotype.Service;

/**
 * 会员订单 DB 服务实现
 */
@Service
public class IVipOrderServiceImpl extends ServiceImpl<VipOrderMapper, VipOrder> implements IVipOrderService {
}
