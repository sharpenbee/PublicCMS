package com.publiccms.logic.service;

import java.io.File;
import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.lionsoul.ip2region.service.Config;
import org.lionsoul.ip2region.service.InvalidConfigException;
import org.lionsoul.ip2region.service.Ip2Region;
import org.lionsoul.ip2region.xdb.XdbException;
import org.springframework.stereotype.Service;

import com.publiccms.common.constants.CommonConstants;
import com.publiccms.common.tools.AnalyzerDictUtils;
import com.publiccms.common.tools.CommonUtils;
import com.publiccms.views.pojo.entities.IpRegion;

import jakarta.annotation.PreDestroy;

@Service
public class IpRegionServiceImpl implements IpRegionService {

    private static Ip2Region ip2Region = null;

    private synchronized void init() {
        if (null == ip2Region) {
            try {
                File ipv4 = getFilePath("ip2region_v4.xdb");
                File ipv6 = getFilePath("ip2region_v6.xdb");
                Config v4Config = null;
                if (ipv4.exists()) {
                    v4Config = Config.custom().setCachePolicy(Config.VIndexCache).setSearchers(20)
                            .setCacheSliceBytes(20 * 1024 * 1024).setXdbFile(ipv4).asV4();
                } else {
                    v4Config = Config.custom().setCachePolicy(Config.BufferCache)
                            .setXdbInputStream(IpRegionServiceImpl.class.getResourceAsStream("/ip2region_v4.xdb"))
                            .setCacheSliceBytes(20 * 1024 * 1024).asV4();
                }
                Config v6Config = null;
                if (ipv6.exists()) {
                    v6Config = Config.custom().setCachePolicy(Config.VIndexCache).setSearchers(20)
                            .setCacheSliceBytes(50 * 1024 * 1024).setXdbFile(ipv6).asV6();
                }
                ip2Region = Ip2Region.create(v4Config, v6Config);
            } catch (IOException | XdbException | InvalidConfigException e) {
            }
        }
    }

    private File getFilePath(String path) {
        File file = new File(CommonUtils.joinString(CommonConstants.CMS_FILEPATH, AnalyzerDictUtils.DIR_DICT, path));
        return file;
    }

    @Override
    public IpRegion getIpRegion(String ip) {
        if (CommonUtils.notEmpty(ip)) {
            try {
                init();
                if (null != ip2Region) {
                    return parseIpRegion(ip2Region.search(ip));
                }
            } catch (Exception e) {
            }
        }
        return null;
    }

    private IpRegion parseIpRegion(String region) {
        if (null == region) {
            return null;
        }
        IpRegion ipRegion = new IpRegion(region);
        String[] strings = StringUtils.split(region, '|');
        if (strings.length > 0 && !"0".equals(strings[0])) {
            ipRegion.setCountry(strings[0]);
        }
        if (strings.length > 1 && !"0".equals(strings[1])) {
            ipRegion.setProvince(strings[1]);
        }
        if (strings.length > 2 && !"0".equals(strings[2])) {
            ipRegion.setCity(strings[2]);
        }
        if (strings.length > 3 && !"0".equals(strings[3])) {
            ipRegion.setOperator(strings[3]);
        }
        return ipRegion;
    }

    @PreDestroy
    public void destroy() {
        if (null != ip2Region) {
            try {
                ip2Region.close();
            } catch (InterruptedException e) {
            }
        }
    }
}
