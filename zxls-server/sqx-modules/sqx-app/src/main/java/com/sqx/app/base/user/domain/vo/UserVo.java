package com.sqx.app.base.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户资料 VO（含律师扩展字段）
 */
@Data
public class UserVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名/昵称")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "手机号（前端别名）")
    private String phoneNo;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "邀请码")
    private String invitationCode;

    @Schema(description = "上级邀请码（一级）")
    private String superiorInvitationCode;

    @Schema(description = "二级邀请码")
    private String secondInvitationCode;

    @Schema(description = "一级分佣比例")
    private java.math.BigDecimal zhiRate;

    @Schema(description = "二级分佣比例")
    private java.math.BigDecimal feiRate;

    @Schema(description = "分销收益")
    private java.math.BigDecimal inviteMoney;

    @Schema(description = "是否会员 0否 1是")
    private Integer isVip;

    @Schema(description = "会员到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vipExpireTime;

    @Schema(description = "律师会员 0否 1是")
    private Integer practitionerIsVip;

    @Schema(description = "律师会员到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime practitionerVipExpireTime;

    @Schema(description = "关联律师ID，无则 null")
    private Long practitionerId;

    @Schema(description = "入驻审核状态 0未申请 1审核中 2已通过 3已拒绝")
    private Integer auditStatus;

    @Schema(description = "审核拒绝原因")
    private String rejectReason;

    @Schema(description = "职称")
    private String professionalTitle;

    @Schema(description = "是否平台认证")
    private Boolean certified;

    @Schema(description = "用户类型")
    private Integer userType;

    @Schema(description = "账户状态 1正常 2禁用")
    private Integer status;
}
