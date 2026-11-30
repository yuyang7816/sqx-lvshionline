package com.sqx.app.consulting.practitioner.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端律师入驻审核列表/详情
 */
@Data
public class PractitionerAuditVo {

    @Schema(description = "律师ID")
    private Long id;

    @Schema(description = "关联用户ID")
    private Long userId;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "个人简介")
    private String introduction;

    @Schema(description = "入驻审核状态 auditStatus")
    private Integer auditStatus;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "职称文案")
    private String titles;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "身份证号（与入驻表单字段对齐）")
    private String idCardNumber;

    @Schema(description = "身份证正面图")
    private String idCardFrontUrl;

    @Schema(description = "身份证反面图")
    private String idCardBackUrl;

    @Schema(description = "证书图片 JSON / 列表")
    private String certificateUrls;

    @Schema(description = "证书图片 URL 列表")
    private List<String> certificateUrlList;

    @Schema(description = "职称编码列表")
    private List<String> titleCodeList;

    @Schema(description = "职称名称列表")
    private List<String> titleNameList;

    @Schema(description = "擅长领域ID列表")
    private List<Long> troubleIds;

    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;

    @Schema(description = "上架状态：0下架 1上架")
    private Integer shelfStatus;

    @Schema(description = "排序权重")
    private Integer sortWeight;

    @Schema(description = "在线状态 onlineStatus")
    private Integer onlineStatus;

    @Schema(description = "从业年限")
    private Integer workYears;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "评分")
    private BigDecimal score;

    @Schema(description = "服务人次")
    private Integer serviceCount;

    @Schema(description = "擅长领域名称")
    private List<String> troubleNames;

    @Schema(description = "是否有效律师会员")
    private Boolean practitionerIsVip;

    @Schema(description = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
