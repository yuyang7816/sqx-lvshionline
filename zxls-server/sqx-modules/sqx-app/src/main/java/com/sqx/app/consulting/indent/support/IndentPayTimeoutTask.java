package com.sqx.app.consulting.indent.support;

import com.sqx.app.consulting.indent.service.IndentBizService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 待付款订单超时关单（§5.1 失败补偿）
 */
@Slf4j
@Component
public class IndentPayTimeoutTask {

    @Resource
    private IndentBizService indentBizService;

    /** 每分钟扫描一次超时未付款订单 */
    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void closeExpiredOrders() {
        try {
            indentBizService.closeExpiredUnpaidOrders();
        } catch (Exception e) {
            log.error("超时关单任务异常", e);
        }
    }
}
