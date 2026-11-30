package com.sqx.app.consulting.customerService.domain.entity;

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
import java.time.LocalDateTime;

/**
 * 客服配置
 */
@Getter
@Setter
@TableName("customer_service_config")
@Schema(name = "CustomerServiceConfig", description = "客服配置")
public class CustomerServiceConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "客服电话")
    @TableField("phone")
    private String phone;

    @Schema(description = "企业微信客服链接")
    @TableField("wecom_url")
    private String wecomUrl;

    @Schema(description = "企业微信 corpId")
    @TableField("wecom_corp_id")
    private String wecomCorpId;

    @Schema(description = "客服二维码图片地址")
    @TableField("qrcode_url")
    private String qrcodeUrl;

    @Schema(description = "在线服务时间说明")
    @TableField("online_time")
    private String onlineTime;

    @Schema(description = "优先展示类型：1电话 2企微 3二维码")
    @TableField("type")
    private Integer type;

    @Schema(description = "状态：0停用 1启用")
    @TableField("status")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
