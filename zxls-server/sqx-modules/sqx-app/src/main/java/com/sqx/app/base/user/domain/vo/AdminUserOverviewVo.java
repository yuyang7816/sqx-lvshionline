package com.sqx.app.base.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端用户360概览
 */
@Data
public class AdminUserOverviewVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "状态 1正常 2禁用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "注册时间")
    private LocalDateTime createTime;

    @Schema(description = "律师ID，非律师为 null")
    private Long practitionerId;

    @Schema(description = "律师审核状态 auditStatus，非律师为 null")
    private Integer auditStatus;

    @Schema(description = "钱包余额，无钱包为 null")
    private BigDecimal walletBalance;

    @Schema(description = "律师收益余额，无钱包为 null")
    private BigDecimal incomeBalance;

    @Schema(description = "小程序 openId")
    private String openId;

    @Schema(description = "作为下单用户的订单数")
    private Long orderCount;

    @Schema(description = "作为律师的接单数，非律师为 null")
    private Long practitionerOrderCount;

    @Schema(description = "是否会员 0否 1是")
    private Integer isVip;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "会员到期时间")
    private LocalDateTime vipExpireTime;

    @Schema(description = "律师会员 0否 1是")
    private Integer practitionerIsVip;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "律师会员到期时间")
    private LocalDateTime practitionerVipExpireTime;

    @Schema(description = "邀请码")
    private String invitationCode;

    @Schema(description = "一级邀请码")
    private String superiorInvitationCode;

    @Schema(description = "二级邀请码")
    private String secondInvitationCode;

    @Schema(description = "一级分佣比例")
    private BigDecimal zhiRate;

    @Schema(description = "二级分佣比例")
    private BigDecimal feiRate;

    @Schema(description = "分销收益")
    private BigDecimal inviteMoney;
}
