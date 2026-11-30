package com.sqx.app.base.index.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.index.domain.vo.MyDataVo;
import com.sqx.app.base.index.service.MyDataService;
import com.sqx.app.consulting.common.enums.CouponStatus;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.coupon.db.service.ICouponUserService;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 我的页统计实现
 */
@Service
public class MyDataServiceImpl implements MyDataService {

    @Resource
    private IUserFollowService iUserFollowService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private ICouponUserService iCouponUserService;

    @Override
    public MyDataVo getMyData(Long userId) {
        MyDataVo vo = new MyDataVo();
        vo.setFollowCount(iUserFollowService.count(new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getUserId, userId)));
        vo.setOrderCount(iIndentService.count(new QueryWrapper<Indent>().lambda()
                .eq(Indent::getUserId, userId)
                .notIn(Indent::getOrderStatus,
                        Arrays.asList(OrderStatus.CANCELLED.getCode(), OrderStatus.REFUNDED.getCode()))));
        vo.setCouponCount(iCouponUserService.count(new QueryWrapper<CouponUser>().lambda()
                .eq(CouponUser::getUserId, userId)
                .eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                .and(w -> w.isNull(CouponUser::getExpireTime)
                        .or()
                        .gt(CouponUser::getExpireTime, LocalDateTime.now()))));
        return vo;
    }
}
