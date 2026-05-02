package com.publiccms.controller.web.cms;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.publiccms.common.annotation.Csrf;
import com.publiccms.common.tools.RequestUtils;
import com.publiccms.entities.cms.CmsContent;
import com.publiccms.entities.cms.CmsUserLike;
import com.publiccms.entities.cms.CmsUserLikeId;
import com.publiccms.entities.sys.SysSite;
import com.publiccms.entities.sys.SysUser;
import com.publiccms.logic.service.cms.CmsContentService;
import com.publiccms.logic.service.cms.CmsUserLikeService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

/**
 * LikeController - Content Like Management
 */
@Controller
@RequestMapping("like")
public class LikeController {
    protected final Log log = LogFactory.getLog(getClass());

    /**
     * @param site
     * @param user
     * @param contentId
     * @param request
     * @return
     */
    @RequestMapping("like")
    @Csrf
    @ResponseBody
    public boolean like(@RequestAttribute SysSite site, @SessionAttribute SysUser user, long contentId,
            HttpServletRequest request) {
        return like(site, user.getId(), contentId, true, request);
    }

    /**
     * @param site
     * @param user
     * @param contentId
     * @param request
     * @return
     */
    @RequestMapping("unlike")
    @Csrf
    @ResponseBody
    public boolean unlike(@RequestAttribute SysSite site, @SessionAttribute SysUser user, long contentId,
            HttpServletRequest request) {
        return like(site, user.getId(), contentId, false, request);
    }

    private boolean like(SysSite site, long userId, long contentId, boolean like, HttpServletRequest request) {
        CmsUserLikeId id = new CmsUserLikeId(userId, contentId);
        CmsUserLike entity = service.getEntity(id);
        if (like && null == entity || !like && null != entity) {
            String ip = RequestUtils.getIpAddress(request);
            CmsContent content = contentService.updateLikes(site.getId(), contentId, like ? 1 : -1);
            if (null != content) {
                if (like) {
                    entity = new CmsUserLike();
                    entity.setId(id);
                    entity.setIp(ip);
                    service.save(entity);
                } else {
                    service.delete(id);
                }
            } else if (!like) {
                service.delete(id);
            }
            return true;
        }
        return false;
    }

    @Resource
    private CmsUserLikeService service;
    @Resource
    private CmsContentService contentService;
}
