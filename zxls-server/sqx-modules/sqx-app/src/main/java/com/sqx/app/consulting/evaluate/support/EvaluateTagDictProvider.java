package com.sqx.app.consulting.evaluate.support;

import com.sqx.app.consulting.evaluate.domain.vo.DictItemVo;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价标签字典（§4.5.3，type=评价标签）
 */
public final class EvaluateTagDictProvider {

    /** 与前端 evaluate.vue 入参 type 一致 */
    public static final String TYPE_EVALUATE_TAG = "评价标签";

    private static final List<String> TAGS = Collections.unmodifiableList(Arrays.asList(
            "耐心专业",
            "回复及时",
            "解答清晰",
            "态度友好",
            "帮助很大",
            "经验丰富",
            "沟通顺畅",
            "建议实用"
    ));

    private EvaluateTagDictProvider() {
    }

    public static List<DictItemVo> listByType(String type) {
        if (!TYPE_EVALUATE_TAG.equals(type)) {
            return Collections.emptyList();
        }
        return TAGS.stream().map(EvaluateTagDictProvider::toItem).collect(Collectors.toList());
    }

    private static DictItemVo toItem(String label) {
        DictItemVo vo = new DictItemVo();
        vo.setValue(label);
        vo.setDictLabel(label);
        vo.setDictValue(label);
        return vo;
    }
}
