package com.publiccms.views.pojo.oauth;

import java.io.Serializable;

/**
 *
 * UserInfo
 *
 */
public class OauthUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private String openId;
    private String unionId;
    private String nickname;

    /**
     * @param openId
     * @param nickname
     */
    public OauthUser(String openId, String nickname) {
        this.openId = openId;
        this.nickname = nickname;
    }

    /**
     * @param openId
     * @param unionId
     * @param nickname
     */
    public OauthUser(String openId, String unionId, String nickname) {
        this.openId = openId;
        this.unionId = unionId;
        this.nickname = nickname;
    }

    /**
     * @return
     */
    public String getOpenId() {
        return openId;
    }

    /**
     * @param openId
     */
    public void setOpenId(String openId) {
        this.openId = openId;
    }

    /**
     * @return
     */
    public String getUnionId() {
        return unionId;
    }

    /**
     * @param unionId
     */
    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    /**
     * @return
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @param nickname
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

}
