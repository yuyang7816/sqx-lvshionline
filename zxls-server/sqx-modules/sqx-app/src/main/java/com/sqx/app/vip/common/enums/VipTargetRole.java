package com.sqx.app.vip.common.enums;

import java.util.Objects;

/**
 * 会员适用端：用户端 / 律师端
 */
public enum VipTargetRole {

    /** 用户端（求助者）会员 */
    USER(1),

    /** 律师端会员 */
    PRACTITIONER(2);

    private final int code;

    VipTargetRole(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static VipTargetRole fromCode(Integer code) {
        if (code == null) {
            return USER;
        }
        for (VipTargetRole role : values()) {
            if (role.code == code) {
                return role;
            }
        }
        return USER;
    }

    public static boolean isValid(Integer code) {
        return Objects.equals(code, USER.code) || Objects.equals(code, PRACTITIONER.code);
    }

    public boolean matches(Integer code) {
        return Objects.equals(this.code, code);
    }
}
