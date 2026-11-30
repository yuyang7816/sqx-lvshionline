package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 律师入驻提交入参
 */
@Data
public class PractitionerApplyBo {

    @NotBlank(message = "头像不能为空")
    @Schema(description = "头像 URL")
    private String avatar;

    @NotBlank(message = "姓名不能为空")
    @Schema(description = "真实姓名")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    @Schema(description = "身份证号")
    private String idCardNumber;

    @NotNull(message = "性别不能为空")
    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @NotBlank(message = "个人简介不能为空")
    @Size(max = 200, message = "个人简介不能超过200字")
    @Schema(description = "个人简介")
    private String introduction;

    @NotEmpty(message = "擅长领域不能为空")
    @Schema(description = "擅长领域ID列表")
    private List<Long> troubleIds;

    @NotBlank(message = "身份证正面不能为空")
    @Schema(description = "身份证正面图")
    private String idCardFrontUrl;

    @NotBlank(message = "身份证反面不能为空")
    @Schema(description = "身份证反面图")
    private String idCardBackUrl;

    @NotEmpty(message = "职称不能为空")
    @Schema(description = "职称编码列表")
    private List<String> titleCodes;

    @NotEmpty(message = "职称名称不能为空")
    @Schema(description = "职称名称列表")
    private List<String> titleNames;

    @NotEmpty(message = "证书图片不能为空")
    @Size(max = 5, message = "证书图片最多5张")
    @Schema(description = "证书图片 URL 列表")
    private List<String> certificateUrls;

    @NotNull(message = "请填写从业年限")
    @Min(value = 1, message = "从业年限须为正整数")
    @Max(value = 50, message = "从业年限不能超过50年")
    @Schema(description = "从业年限（正整数，年）")
    private Integer workYears;

    @NotNull(message = "请阅读并同意协议")
    @Schema(description = "是否同意协议")
    private Boolean agreeFlag;

    @NotNull(message = "请填写图文咨询价格")
    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @NotNull(message = "请填写电话咨询价格")
    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;

    @NotBlank(message = "请选择所在城市")
    @Schema(description = "城市编码")
    private String cityCode;

    @NotBlank(message = "请选择所在城市")
    @Schema(description = "城市名称")
    private String cityName;
}
