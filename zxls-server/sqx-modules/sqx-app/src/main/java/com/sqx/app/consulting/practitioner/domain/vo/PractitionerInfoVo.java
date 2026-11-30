package com.sqx.app.consulting.practitioner.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 律师详情 VO
 */
@Data
public class PractitionerInfoVo {

    @Schema(description = "律师ID")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别")
    private Integer sex;

    @Schema(description = "是否平台认证")
    private Boolean certified;

    @Schema(description = "审核状态")
    private Integer auditStatus;

    @Schema(description = "职称文案")
    private String professionalTitle;

    @Schema(description = "资质证书图片 URL 列表")
    private List<String> certificateUrls;

    @Schema(description = "个人简介")
    private String introduction;

    @Schema(description = "个人简介（前端兼容字段）")
    private String description;

    @Schema(description = "从业年限")
    private Integer workYears;

    @Schema(description = "从业年限（前端兼容字段）")
    private Integer licenseYear;

    @Schema(description = "服务人次")
    private Integer serviceCount;

    @Schema(description = "服务人次（前端兼容字段）")
    private Integer served;

    @Schema(description = "好评率")
    private BigDecimal goodRate;

    @Schema(description = "综合评分")
    private BigDecimal finalScore;

    @Schema(description = "在线状态")
    private Integer onlineStatus;

    @Schema(description = "当前用户是否已关注")
    private Boolean follow;

    @Schema(description = "当前用户是否已关注（前端兼容字段）")
    private Boolean isFollow;

    @Schema(description = "关注数")
    private Long followCount;

    @Schema(description = "擅长标签")
    private List<PractitionerTroubleTagVo> troubles;

    @Schema(description = "擅长解决说明")
    private List<String> troubleDescs;

    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;

    @Schema(description = "电话脱敏")
    private String phoneMask;

    @Schema(description = "律师绑定用户ID")
    private Long userId;

    @Schema(description = "是否律师会员（有效期内）")
    private Boolean isVip;

    @Schema(description = "评价预览")
    private List<PractitionerCommentPreviewVo> commentPreview;
}
