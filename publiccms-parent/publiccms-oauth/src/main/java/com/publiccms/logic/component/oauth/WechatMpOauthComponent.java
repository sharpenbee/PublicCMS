package com.publiccms.logic.component.oauth;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.publiccms.common.base.oauth.AbstractOauth;
import com.publiccms.common.constants.Constants;
import com.publiccms.common.tools.CommonUtils;
import com.publiccms.views.pojo.oauth.OauthAccess;
import com.publiccms.views.pojo.oauth.OauthConfig;
import com.publiccms.views.pojo.oauth.OauthUser;

/**
 *
 * 微信公众号OAuth登录组件
 * 与微信开放平台扫码登录不同，公众号使用oauth2/authorize接口
 * 
 */
@Component
public class WechatMpOauthComponent extends AbstractOauth {

    public WechatMpOauthComponent() {
        super("wechatMp");
    }

    /*
     * 微信公众号网页授权
     * https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/Wechat_webpage_authorization.html
     * 
     * 两种scope:
     * - snsapi_base: 静默授权，仅获取openid，用户无感知
     * - snsapi_userinfo: 弹出授权页面，可获取用户昵称、头像等信息
     */
    @Override
    public String getAuthorizeUrl(short siteId, String state, boolean mobile) {
        OauthConfig config = getConfig(siteId);
        if (null != config) {
            StringBuilder sb = new StringBuilder("https://open.weixin.qq.com/connect/oauth2/authorize?appid=");
            sb.append(config.getAppKey())
              .append("&redirect_uri=").append(config.getReturnUrl())
              .append("&response_type=code&scope=snsapi_userinfo&state=").append(state)
              .append("#wechat_redirect");
            return sb.toString();
        }
        return null;
    }

    /*
     * 通过code换取网页授权access_token
     * 接口返回: access_token, expires_in, refresh_token, openid, scope, unionid(如有)
     */
    @Override
    public OauthAccess getAccessToken(short siteId, String code) throws IOException {
        OauthConfig config = getConfig(siteId);
        if (null != config) {
            StringBuilder sb = new StringBuilder("https://api.weixin.qq.com/sns/oauth2/access_token?appid=");
            sb.append(config.getAppKey())
              .append("&secret=").append(config.getAppSecret())
              .append("&code=").append(code)
              .append("&grant_type=authorization_code");
            String html = get(sb.toString());
            Map<String, Object> map = Constants.objectMapper.readValue(html, 
                Constants.objectMapper.getTypeFactory().constructMapType(HashMap.class, String.class, Object.class));
            if (null != map.get("access_token")) {
                String openId = (String) map.get("openid");
                String unionId = (String) map.get("unionid");
                return new OauthAccess(code, (String) map.get("access_token"), openId, unionId);
            }
        }
        return null;
    }

    /*
     * 拉取用户信息
     * https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/Wechat_webpage_authorization.html
     * 
     * 接口返回: openid, nickname, sex, province, city, country, headimgurl, privilege, unionid(如有)
     */
    @Override
    public OauthUser getUserInfo(short siteId, OauthAccess oauthAccess) throws IOException {
        if (null != oauthAccess) {
            StringBuilder sb = new StringBuilder("https://api.weixin.qq.com/sns/userinfo?access_token=");
            sb.append(oauthAccess.getAccessToken())
              .append("&openid=").append(oauthAccess.getOpenId())
              .append("&lang=zh_CN");
            String html = get(sb.toString());
            if (CommonUtils.notEmpty(html)) {
                Map<String, Object> map = Constants.objectMapper.readValue(html, 
                    Constants.objectMapper.getTypeFactory().constructMapType(HashMap.class, String.class, Object.class));
                if (null != map.get("errcode")) {
                    log.error(CommonUtils.joinString("get wechat user info error:", map.get("errcode"), ",", map.get("errmsg")));
                    return null;
                }
                String unionId = (String) map.get("unionid");
                if (CommonUtils.empty(unionId)) {
                    unionId = oauthAccess.getUnionId();
                }
                return new OauthUser(oauthAccess.getOpenId(), unionId, (String) map.get("nickname"));
            }
        }
        return null;
    }
}
