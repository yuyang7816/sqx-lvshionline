package com.sqx.app.vip.common.support;

/**
 * 律师会员列表排序权益落地：
 * <ul>
 *   <li>优先推荐：有效 VIP 进入综合推荐池并整组前置</li>
 *   <li>影响力加速：有效 VIP 在运营权重上额外加分，提升曝光</li>
 * </ul>
 */
public final class PractitionerVipRankSupport {

    /** 影响力加速：有效 VIP 额外曝光权重（加在 sort_weight 上） */
    public static final int EXPOSURE_BOOST = 1000;

    private PractitionerVipRankSupport() {
    }

    /**
     * 有效律师 VIP 判定 SQL 片段（用于 CASE / EXISTS）。
     */
    public static String activeVipExistsSql() {
        return "EXISTS ("
                + "SELECT 1 FROM tb_user u "
                + "WHERE u.user_id = practitioner.user_id "
                + "AND u.practitioner_is_vip = 1 "
                + "AND (u.practitioner_vip_expire_time IS NULL OR u.practitioner_vip_expire_time > NOW())"
                + ")";
    }

    /**
     * 综合推荐排序：优先推荐（VIP 前置）+ 影响力加速（权重加分）+ 原有维度。
     */
    public static String defaultRecommendOrderBySql() {
        String vip = activeVipExistsSql();
        return "ORDER BY (CASE WHEN " + vip + " THEN 1 ELSE 0 END) DESC, "
                + "(IFNULL(sort_weight, 0) + CASE WHEN " + vip + " THEN " + EXPOSURE_BOOST + " ELSE 0 END) DESC, "
                + "IFNULL(score, 0) DESC, online_status DESC, id DESC";
    }
}
