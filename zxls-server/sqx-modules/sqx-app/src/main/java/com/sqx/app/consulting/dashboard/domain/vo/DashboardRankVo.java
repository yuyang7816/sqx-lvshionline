package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 排行列表
 */
@Data
public class DashboardRankVo {

    @Schema(description = "律师成交 TOP")
    private List<PractitionerRank> practitionerRanks = new ArrayList<>();

    @Schema(description = "高金额订单 TOP")
    private List<OrderRank> orderRanks = new ArrayList<>();

    @Data
    public static class PractitionerRank {
        private Long practitionerId;
        private String practitionerName;
        private Long orderCount;
        private BigDecimal gmv;
    }

    @Data
    public static class OrderRank {
        private Long orderId;
        private String orderNo;
        private String practitionerName;
        private Integer consultType;
        private String consultTypeName;
        private BigDecimal payAmount;
        private Integer orderStatus;
        private String orderStatusName;
        private String createTime;
    }
}
