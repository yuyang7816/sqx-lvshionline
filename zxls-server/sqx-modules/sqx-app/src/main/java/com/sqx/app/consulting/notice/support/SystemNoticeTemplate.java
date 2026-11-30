package com.sqx.app.consulting.notice.support;

import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.Map;

/**
 * 系统通知模板占位符渲染
 */
public final class SystemNoticeTemplate {

    private SystemNoticeTemplate() {
    }

    public static String render(String template, Map<String, String> vars) {
        if (StringUtils.isBlank(template)) {
            return "";
        }
        Map<String, String> safeVars = vars == null ? Collections.emptyMap() : vars;
        String result = template;
        for (Map.Entry<String, String> entry : safeVars.entrySet()) {
            String key = entry.getKey();
            if (StringUtils.isBlank(key)) {
                continue;
            }
            String value = entry.getValue() == null ? "" : entry.getValue();
            result = result.replace("{" + key + "}", value);
        }
        // 未替换占位符置空，避免露出 {reason}
        return result.replaceAll("\\{[a-zA-Z0-9_]+}", "");
    }
}
