package com.sqx.app.consulting.practitioner.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 律师列表查询入参（§4.2.3）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PractitionerListBo extends PageParam {

    @Schema(description = "姓名/职称模糊搜索")
    private String keyword;

    @Schema(description = "法律分类ID多选")
    private List<Long> troubleIds;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "排序字段：default/price/comment/served")
    private String sortBy;

    @Schema(description = "排序方向：asc/desc")
    private String sortOrder;
}
