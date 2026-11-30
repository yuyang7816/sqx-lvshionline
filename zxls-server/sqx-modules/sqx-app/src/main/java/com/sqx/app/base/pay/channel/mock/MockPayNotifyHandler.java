package com.sqx.app.base.pay.channel.mock;

import com.sqx.common.pay.notify.IPayNotifyBusinessService;
import com.sqx.common.pay.notify.IPayNotifyHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 测试环境模拟支付回调（§8.7 mock notify）
 */
@Slf4j
@Component
@Profile("!prod")
public class MockPayNotifyHandler implements IPayNotifyHandler {

    private static final String MOCK_CHANNEL = "mock";

    @Resource
    private ObjectProvider<IPayNotifyBusinessService> businessServiceProvider;

    @Override
    public boolean support(String channel) {
        return Objects.equals(channel, MOCK_CHANNEL);
    }

    @Override
    public String handler(HttpServletRequest request) {
        String orderNo = request.getParameter("orderNo");
        if (StringUtils.isBlank(orderNo)) {
            orderNo = request.getParameter("outTradeNo");
        }
        if (StringUtils.isBlank(orderNo)) {
            log.warn("mock notify 缺少 orderNo");
            return "fail";
        }
        IPayNotifyBusinessService businessService = businessServiceProvider.getIfAvailable();
        if (businessService == null) {
            log.error("未找到 IPayNotifyBusinessService 实现");
            return "fail";
        }
        businessService.onPaymentSuccess(MOCK_CHANNEL, orderNo, "MOCK_" + System.currentTimeMillis());
        return "success";
    }
}
