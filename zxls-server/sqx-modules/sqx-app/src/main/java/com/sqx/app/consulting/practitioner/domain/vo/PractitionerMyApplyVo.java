package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 我的入驻申请详情（表单回填）
 */
@Data
public class PractitionerMyApplyVo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "审核状态 0未申请 1审核中 2已通过 3已拒绝")
    private Integer auditStatus;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "身份证号")
    private String idCardNumber;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "个人简介")
    private String introduction;

    @Schema(description = "擅长领域ID列表")
    private List<Long> troubleIds;

    @Schema(description = "身份证正面图")
    private String idCardFrontUrl;

    @Schema(description = "身份证反面图")
    private String idCardBackUrl;

    @Schema(description = "职称编码列表")
    private List<String> titleCodes;

    @Schema(description = "职称名称列表")
    private List<String> titleNames;

    @Schema(description = "证书图片 URL 列表")
    private List<String> certificateUrls;

    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;

    @Schema(description = "从业年限（年）")
    private Integer workYears;

    @Schema(description = "图文咨询最低价")
    private BigDecimal graphicPriceMin;

    @Schema(description = "图文咨询最高价")
    private BigDecimal graphicPriceMax;

    @Schema(description = "电话咨询最低价")
    private BigDecimal phonePriceMin;

    @Schema(description = "电话咨询最高价")
    private BigDecimal phonePriceMax;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "城市名称")
    private String cityName;
}
