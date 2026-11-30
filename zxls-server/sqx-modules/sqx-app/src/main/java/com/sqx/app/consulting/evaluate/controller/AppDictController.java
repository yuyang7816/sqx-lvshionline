package com.sqx.app.consulting.evaluate.controller;

import com.sqx.app.consulting.evaluate.domain.vo.DictItemVo;
import com.sqx.app.consulting.evaluate.service.EvaluateBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端-字典（§4.5.3）
 */
@Tag(name = "用户端-字典", description = "评价标签等字典")
@RestController
@RequestMapping("/app/dict")
public class AppDictController {

    @Resource
    private EvaluateBizService evaluateBizService;

    @Operation(summary = "字典列表（前端 selectDictList）")
    @GetMapping("selectDictList")
    public Result<List<DictItemVo>> selectDictList(@RequestParam("type") String type) {
        return Result.success(evaluateBizService.selectDictList(type));
    }
}
