package com.sqx.app.consulting.practitioner.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 律师（practitioner）
 */
@Getter
@Setter
@TableName("practitioner")
@Schema(name = "Practitioner", description = "律师")
public class Practitioner implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "律师ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "姓名")
    @TableField("name")
    private String name;

    @Schema(description = "头像")
    @TableField("avatar")
    private String avatar;

    @Schema(description = "身份证号")
    @TableField("id_card")
    private String idCard;

    @Schema(description = "身份证正面图")
    @TableField("id_card_front_url")
    private String idCardFrontUrl;

    @Schema(description = "身份证反面图")
    @TableField("id_card_back_url")
    private String idCardBackUrl;

    @Schema(description = "性别")
    @TableField("sex")
    private Integer sex;

    @Schema(description = "个人简介")
    @TableField("introduction")
    private String introduction;

    @Schema(description = "入驻审核状态 auditStatus：0未申请 1审核中 2已通过 3已拒绝")
    @TableField("audit_status")
    private Integer auditStatus;

    @Schema(description = "审核拒绝原因")
    @TableField("reject_reason")
    private String rejectReason;

    @Schema(description = "职称文案")
    @TableField("titles")
    private String titles;

    @Schema(description = "职称编码 JSON")
    @TableField("title_codes")
    private String titleCodes;

    @Schema(description = "证书图片 JSON")
    @TableField("certificate_urls")
    private String certificateUrls;

    @Schema(description = "联系电话")
    @TableField("phone")
    private String phone;

    @Schema(description = "图文咨询价格")
    @TableField("graphic_price")
    private BigDecimal graphicPrice;

    @Schema(description = "电话咨询价格")
    @TableField("phone_price")
    private BigDecimal phonePrice;

    @Schema(description = "在线状态 onlineStatus/shopState：0离线 1在线")
    @TableField("online_status")
    private Integer onlineStatus;

    @Schema(description = "上架状态：0下架 1上架")
    @TableField("shelf_status")
    private Integer shelfStatus;

    @Schema(description = "排序权重，越大越靠前")
    @TableField("sort_weight")
    private Integer sortWeight;

    @Schema(description = "评分")
    @TableField("score")
    private BigDecimal score;

    @Schema(description = "服务人次")
    @TableField("service_count")
    private Integer serviceCount;

    @Schema(description = "从业年限")
    @TableField("work_years")
    private Integer workYears;

    @Schema(description = "城市编码")
    @TableField("city_code")
    private String cityCode;

    @Schema(description = "城市名称")
    @TableField("city_name")
    private String cityName;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
