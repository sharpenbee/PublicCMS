package com.publiccms.controller.admin;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.publiccms.common.annotation.Csrf;
import com.publiccms.common.constants.CommonConstants;
import com.publiccms.common.tools.CommonUtils;
import com.publiccms.entities.sys.SysUser;
import com.publiccms.entities.sys.SysUserSetting;
import com.publiccms.entities.sys.SysUserSettingId;
import com.publiccms.logic.service.sys.SysUserSettingService;

import jakarta.annotation.Resource;

@Controller
@RequestMapping("theme")
public class ThemeAdminController {
    @Resource
    private SysUserSettingService settingService;

    public static final String THEME_MODE_LIGHT = "light";
    public static final String THEME_MODE_DARK = "dark";

    @GetMapping(value = "getMode")
    @ResponseBody
    public Map<String, Object> getMode(@SessionAttribute SysUser admin) {
        Map<String, Object> result = new HashMap<>();
        SysUserSetting setting = settingService
                .getEntity(new SysUserSettingId(admin.getId(), SysUserSettingService.SETTINGS_CODE_THEME_MODE));
        if (null != setting && CommonUtils.notEmpty(setting.getData())) {
            result.put("mode", setting.getData());
        } else {
            result.put("mode", THEME_MODE_LIGHT);
        }
        result.put(CommonConstants.MESSAGE, CommonConstants.TEMPLATE_DONE);
        return result;
    }

    @PostMapping(value = "saveMode")
    @Csrf
    @ResponseBody
    public Map<String, Object> saveMode(@SessionAttribute SysUser admin, String mode) {
        Map<String, Object> result = new HashMap<>();
        if (CommonUtils.empty(mode)) {
            mode = THEME_MODE_LIGHT;
        }
        if (!THEME_MODE_LIGHT.equals(mode) && !THEME_MODE_DARK.equals(mode)) {
            mode = THEME_MODE_LIGHT;
        }
        settingService.getOrCreateOrUpdate(admin.getId(), SysUserSettingService.SETTINGS_CODE_THEME_MODE, mode);
        result.put("mode", mode);
        result.put(CommonConstants.MESSAGE, CommonConstants.TEMPLATE_DONE);
        return result;
    }
}
