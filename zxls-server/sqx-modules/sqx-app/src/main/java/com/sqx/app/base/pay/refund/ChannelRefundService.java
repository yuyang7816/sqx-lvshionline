package com.sqx.app.base.pay.refund;

import com.sqx.app.consulting.indent.domain.entity.Indent;

/**
 * 原路退款
 */
public interface ChannelRefundService {

    void refundIndent(Indent indent);
}
