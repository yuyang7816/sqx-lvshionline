package com.sqx.app.consulting.notice.domain.enums;

/**
 * 系统通知事件分类（管理端筛选用；落库仍用细粒度 event_code）
 */
public enum SystemNoticeCategory {

    ORDER("ORDER", "订单"),
    CONSULT("CONSULT", "咨询"),
    VIP("VIP", "会员"),
    COUPON("COUPON", "优惠券"),
    WALLET("WALLET", "钱包"),
    FANS("FANS", "粉丝"),
    ACCOUNT("ACCOUNT", "账户"),
    AUDIT("AUDIT", "入驻审核"),
    FEEDBACK("FEEDBACK", "投诉反馈"),
    SYSTEM("SYSTEM", "系统"),
    OTHER("OTHER", "其他"),
    ;

    private final String code;
    private final String label;

    SystemNoticeCategory(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static SystemNoticeCategory fromCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        for (SystemNoticeCategory item : values()) {
            if (item.code.equalsIgnoreCase(code)) {
                return item;
            }
        }
        return null;
    }
}
