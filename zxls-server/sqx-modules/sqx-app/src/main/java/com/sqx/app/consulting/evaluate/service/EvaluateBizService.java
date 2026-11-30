package com.sqx.app.consulting.evaluate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.evaluate.domain.bo.AddEvaluateBo;
import com.sqx.app.consulting.evaluate.domain.bo.PagePractitionerCommentBo;
import com.sqx.app.consulting.evaluate.domain.bo.PractitionerCommentPageBo;
import com.sqx.app.consulting.evaluate.domain.vo.DictItemVo;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateCommentVo;

import java.util.List;

/**
 * 评价业务（§4.5）
 */
public interface EvaluateBizService {

    /**
     * 律师评价分页（用户看）
     */
    IPage<EvaluateCommentVo> pagePractitionerComment(PagePractitionerCommentBo bo);

    /**
     * 提交评价：待评价订单→已完成，更新律师评分
     */
    void addEvaluate(AddEvaluateBo bo, Long userId);

    /**
     * 评价标签字典
     */
    List<DictItemVo> selectDictList(String type);

    /**
     * 律师「我的评价」
     */
    IPage<EvaluateCommentVo> practitionerCommentPage(PractitionerCommentPageBo bo, Long userId);
}
