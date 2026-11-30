package com.sqx.app.vip.order.support;

import com.sqx.app.vip.order.service.VipBizService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 会员待付款订单超时关单
 */
@Slf4j
@Component
public class VipPayTimeoutTask {

    @Resource
    private VipBizService vipBizService;

    /** 每分钟扫描一次超时未付款会员订单 */
    @Scheduled(fixedDelay = 60_000, initialDelay = 45_000)
    public void closeExpiredOrders() {
        try {
            vipBizService.closeExpiredUnpaidOrders();
        } catch (Exception e) {
            log.error("会员超时关单任务异常", e);
        }
    }
}
