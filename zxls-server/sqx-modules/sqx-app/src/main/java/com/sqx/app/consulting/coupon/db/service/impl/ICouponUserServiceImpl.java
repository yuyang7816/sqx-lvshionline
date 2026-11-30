package com.sqx.app.consulting.coupon.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.coupon.db.mapper.CouponUserMapper;
import com.sqx.app.consulting.coupon.db.service.ICouponUserService;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import org.springframework.stereotype.Service;

/**
 * 用户优惠券 服务实现类
 */
@Service
public class ICouponUserServiceImpl extends ServiceImpl<CouponUserMapper, CouponUser> implements ICouponUserService {
}
