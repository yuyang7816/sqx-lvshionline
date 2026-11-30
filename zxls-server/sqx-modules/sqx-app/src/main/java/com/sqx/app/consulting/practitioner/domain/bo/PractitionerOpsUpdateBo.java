package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端律师运营资料更新（字段与用户端入驻提交一致）
 */
@Data
public class PractitionerOpsUpdateBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long id;

    @Schema(description = "头像 URL")
    private String avatar;

    @Schema(description = "真实姓名")
    private String name;

    @Schema(description = "身份证号")
    private String idCardNumber;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "个人简介")
    private String introduction;

    @Schema(description = "擅长领域ID列表，传入则重建关联")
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

    @Schema(description = "从业年限")
    private Integer workYears;

    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "联系手机（管理端可改）")
    private String phone;

    @Schema(description = "上架状态：0下架 1上架")
    private Integer shelfStatus;

    @Schema(description = "排序权重")
    private Integer sortWeight;
}
