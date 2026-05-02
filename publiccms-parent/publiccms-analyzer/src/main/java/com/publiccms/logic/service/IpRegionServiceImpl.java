package com.publiccms.logic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.publiccms.views.method.tools.GetIpRegionMethod;
import com.publiccms.views.pojo.entities.IpRegion;

@Service
public class IpRegionServiceImpl implements IpRegionService {

    @Autowired
    private GetIpRegionMethod getIpRegionMethod;

    @Override
    public IpRegion getIpRegion(String ip) {
        return getIpRegionMethod.getRegion(ip);
    }
}
