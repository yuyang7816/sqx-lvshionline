package com.sqx.app.base.common.controller;

import com.sqx.app.base.common.domain.vo.AboutVo;
import com.sqx.app.base.common.domain.vo.AgreementVo;
import com.sqx.app.base.common.domain.vo.VipAssetVo;
import com.sqx.app.base.common.service.CommonAgreementService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

/**
 * 通用协议/内容（sys_config）
 */
@Tag(name = "用户端-通用协议", description = "用户端-通用协议")
@RestController
@RequestMapping("/app/common")
public class AppCommonController {

    private static final int COVER_CONNECT_TIMEOUT_MS = 8000;
    private static final int COVER_READ_TIMEOUT_MS = 15000;

    @Resource
    private CommonAgreementService commonAgreementService;

    @Operation(summary = "按 type 获取协议内容")
    @GetMapping("type/{type}")
    public Result<AgreementVo> getByType(@PathVariable("type") String type) {
        return Result.success(commonAgreementService.getByType(type));
    }

    @Operation(summary = "协议列表（标题来自 sys_config.remark）")
    @GetMapping("agreements")
    public Result<List<AgreementVo>> listAgreements() {
        return Result.success(commonAgreementService.listAgreements());
    }

    @Operation(summary = "关于我们")
    @GetMapping("about")
    public Result<AboutVo> about() {
        return Result.success(commonAgreementService.getAbout());
    }

    @Operation(summary = "会员品牌图（sys_config）")
    @GetMapping("vipAssets")
    public Result<VipAssetVo> vipAssets() {
        return Result.success(commonAgreementService.getVipAssets());
    }

    /**
     * 同源代理邀请封面图，供 H5 canvas 生成海报（规避 OSS CORS）。
     * URL 仅来自 sys_config.invite_friends_cover，不接受外部入参。
     */
    @Operation(summary = "邀请好友封面图（同源代理）")
    @GetMapping("inviteFriendsCover")
    public void inviteFriendsCover(HttpServletResponse response) throws Exception {
        String remoteUrl = commonAgreementService.getInviteFriendsCoverUrl();
        if (StringUtils.isBlank(remoteUrl)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(remoteUrl.trim()).openConnection();
            conn.setConnectTimeout(COVER_CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(COVER_READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                return;
            }
            String contentType = conn.getContentType();
            if (StringUtils.isBlank(contentType) || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
                contentType = guessImageContentType(remoteUrl);
            }
            response.setStatus(HttpServletResponse.SC_OK);
            response.setHeader(HttpHeaders.CACHE_CONTROL, "public, max-age=3600");
            response.setContentType(contentType);
            try (InputStream in = conn.getInputStream(); OutputStream out = response.getOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
                out.flush();
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String guessImageContentType(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains(".jpg") || lower.contains(".jpeg")) {
            return MediaType.IMAGE_JPEG_VALUE;
        }
        if (lower.contains(".webp")) {
            return "image/webp";
        }
        if (lower.contains(".gif")) {
            return MediaType.IMAGE_GIF_VALUE;
        }
        return MediaType.IMAGE_PNG_VALUE;
    }
}
