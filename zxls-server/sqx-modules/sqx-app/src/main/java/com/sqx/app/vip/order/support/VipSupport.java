package com.sqx.app.vip.order.support;

import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.vip.common.enums.VipTargetRole;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 会员状态判定（用户端 / 律师端独立）
 */
public final class VipSupport {

    private VipSupport() {
    }

    /**
     * 用户端会员是否有效（订单折扣等沿用此判定）
     */
    public static boolean isActiveVip(UserEntity user) {
        return isActiveUserVip(user);
    }

    public static boolean isActiveUserVip(UserEntity user) {
        if (user == null || user.getIsVip() == null || user.getIsVip() != 1) {
            return false;
        }
        if (user.getVipExpireTime() != null && !user.getVipExpireTime().isAfter(LocalDateTime.now())) {
            return false;
        }
        return true;
    }

    public static boolean isActivePractitionerVip(UserEntity user) {
        if (user == null || user.getPractitionerIsVip() == null || user.getPractitionerIsVip() != 1) {
            return false;
        }
        if (user.getPractitionerVipExpireTime() != null
                && !user.getPractitionerVipExpireTime().isAfter(LocalDateTime.now())) {
            return false;
        }
        return true;
    }

    public static boolean isActive(UserEntity user, VipTargetRole role) {
        if (role == VipTargetRole.PRACTITIONER) {
            return isActivePractitionerVip(user);
        }
        return isActiveUserVip(user);
    }

    public static LocalDateTime resolveRenewBase(UserEntity user, LocalDateTime now) {
        return resolveUserRenewBase(user, now);
    }

    public static LocalDateTime resolveUserRenewBase(UserEntity user, LocalDateTime now) {
        if (user != null && user.getVipExpireTime() != null && user.getVipExpireTime().isAfter(now)) {
            return user.getVipExpireTime();
        }
        return now;
    }

    public static LocalDateTime resolvePractitionerRenewBase(UserEntity user, LocalDateTime now) {
        if (user != null && user.getPractitionerVipExpireTime() != null
                && user.getPractitionerVipExpireTime().isAfter(now)) {
            return user.getPractitionerVipExpireTime();
        }
        return now;
    }

    public static LocalDateTime resolveRenewBase(UserEntity user, LocalDateTime now, VipTargetRole role) {
        if (role == VipTargetRole.PRACTITIONER) {
            return resolvePractitionerRenewBase(user, now);
        }
        return resolveUserRenewBase(user, now);
    }

    public static boolean isVipOrderNoOwnedByUser(String orderNo, Long userId, Long orderUserId) {
        return Objects.equals(userId, orderUserId);
    }
}
