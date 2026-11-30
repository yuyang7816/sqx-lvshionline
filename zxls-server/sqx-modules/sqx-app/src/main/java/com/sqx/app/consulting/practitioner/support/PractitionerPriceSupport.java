package com.sqx.app.consulting.practitioner.support;

import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerPriceLimitVo;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 律师报价：读取管理端上下限并校验
 */
public final class PractitionerPriceSupport {

    public static final BigDecimal DEFAULT_GRAPHIC_MIN = new BigDecimal("9.90");
    public static final BigDecimal DEFAULT_GRAPHIC_MAX = new BigDecimal("999.00");
    public static final BigDecimal DEFAULT_PHONE_MIN = new BigDecimal("29.00");
    public static final BigDecimal DEFAULT_PHONE_MAX = new BigDecimal("1999.00");

    private PractitionerPriceSupport() {
    }

    public static PractitionerPriceLimitVo load(ISysConfigService configService) {
        PractitionerPriceLimitVo limit = new PractitionerPriceLimitVo();
        limit.setGraphicPriceMin(read(configService, SysConfigConstant.Price.GRAPHIC_MIN, DEFAULT_GRAPHIC_MIN));
        limit.setGraphicPriceMax(read(configService, SysConfigConstant.Price.GRAPHIC_MAX, DEFAULT_GRAPHIC_MAX));
        limit.setPhonePriceMin(read(configService, SysConfigConstant.Price.PHONE_MIN, DEFAULT_PHONE_MIN));
        limit.setPhonePriceMax(read(configService, SysConfigConstant.Price.PHONE_MAX, DEFAULT_PHONE_MAX));
        if (limit.getGraphicPriceMin().compareTo(limit.getGraphicPriceMax()) > 0) {
            limit.setGraphicPriceMin(DEFAULT_GRAPHIC_MIN);
            limit.setGraphicPriceMax(DEFAULT_GRAPHIC_MAX);
        }
        if (limit.getPhonePriceMin().compareTo(limit.getPhonePriceMax()) > 0) {
            limit.setPhonePriceMin(DEFAULT_PHONE_MIN);
            limit.setPhonePriceMax(DEFAULT_PHONE_MAX);
        }
        return limit;
    }

    public static BigDecimal requireQuoted(BigDecimal value, BigDecimal min, BigDecimal max, String label) {
        if (value == null) {
            throw new BizException("请填写" + label);
        }
        BigDecimal normalized = value.setScale(2, RoundingMode.HALF_UP);
        if (normalized.compareTo(min) < 0 || normalized.compareTo(max) > 0) {
            throw new BizException(label + "须在 " + min.toPlainString() + "～" + max.toPlainString() + " 元之间");
        }
        return normalized;
    }

    private static BigDecimal read(ISysConfigService configService, String key, BigDecimal fallback) {
        if (configService == null || StringUtils.isBlank(key)) {
            return fallback;
        }
        try {
            String raw = configService.getConfigValue(key);
            if (StringUtils.isBlank(raw)) {
                return fallback;
            }
            return new BigDecimal(raw.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
