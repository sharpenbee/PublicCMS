package com.publiccms.controller.admin.visit;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.publiccms.entities.sys.SysSite;
import com.publiccms.logic.service.visit.VisitStatisticsService;
import com.publiccms.views.pojo.entities.VisitRegionStatistics;
import com.publiccms.views.pojo.entities.VisitStatistics;

import jakarta.annotation.Resource;

@Controller
@RequestMapping("visitStatistics")
public class VisitStatisticsAdminController {

    @Resource
    private VisitStatisticsService visitStatisticsService;

    private static final SimpleDateFormat DATE_FORMAT_DAY = new SimpleDateFormat("MM-dd");
    private static final SimpleDateFormat DATE_FORMAT_WEEK = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATE_FORMAT_MONTH = new SimpleDateFormat("yyyy-MM");

    @RequestMapping("getStatistics")
    @ResponseBody
    public Map<String, Object> getStatistics(
            @RequestAttribute SysSite site,
            String dimension,
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<VisitStatistics> statisticsList = visitStatisticsService.getStatistics(
                    site.getId(), dimension, startDate, endDate);
            
            List<String> dates = new ArrayList<>();
            List<Long> pvList = new ArrayList<>();
            List<Long> uvList = new ArrayList<>();
            List<Long> ipList = new ArrayList<>();
            
            SimpleDateFormat dateFormat = getDateFormat(dimension);
            
            for (VisitStatistics stats : statisticsList) {
                dates.add(dateFormat.format(stats.getDate()));
                pvList.add(null != stats.getPv() ? stats.getPv() : 0L);
                uvList.add(null != stats.getUv() ? stats.getUv() : 0L);
                ipList.add(null != stats.getIpviews() ? stats.getIpviews() : 0L);
            }
            
            result.put("success", true);
            result.put("dates", dates);
            result.put("pvList", pvList);
            result.put("uvList", uvList);
            result.put("ipList", ipList);
            result.put("dimension", dimension);
            
            long totalPv = 0L;
            long totalUv = 0L;
            long totalIp = 0L;
            for (VisitStatistics stats : statisticsList) {
                totalPv += null != stats.getPv() ? stats.getPv() : 0L;
                totalUv += null != stats.getUv() ? stats.getUv() : 0L;
                totalIp += null != stats.getIpviews() ? stats.getIpviews() : 0L;
            }
            result.put("totalPv", totalPv);
            result.put("totalUv", totalUv);
            result.put("totalIp", totalIp);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return result;
    }

    @RequestMapping("getRegionStatistics")
    @ResponseBody
    public Map<String, Object> getRegionStatistics(
            @RequestAttribute SysSite site,
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
            Integer topN) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (null == topN) {
                topN = 20;
            }
            
            List<VisitRegionStatistics> regionList = visitStatisticsService.getRegionStatistics(
                    site.getId(), startDate, endDate, topN);
            
            List<Map<String, Object>> regionData = new ArrayList<>();
            List<String> regionNames = new ArrayList<>();
            List<Long> regionPv = new ArrayList<>();
            List<Long> regionUv = new ArrayList<>();
            
            for (VisitRegionStatistics stats : regionList) {
                Map<String, Object> regionMap = new HashMap<>();
                String regionName = stats.getRegionName();
                regionNames.add(regionName);
                regionPv.add(null != stats.getPv() ? stats.getPv() : 0L);
                regionUv.add(null != stats.getUv() ? stats.getUv() : 0L);
                
                regionMap.put("name", regionName);
                regionMap.put("pv", stats.getPv());
                regionMap.put("uv", stats.getUv());
                regionMap.put("ipCount", stats.getIpCount());
                regionData.add(regionMap);
            }
            
            result.put("success", true);
            result.put("regionData", regionData);
            result.put("regionNames", regionNames);
            result.put("regionPv", regionPv);
            result.put("regionUv", regionUv);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return result;
    }

    @RequestMapping("getSummary")
    @ResponseBody
    public Map<String, Object> getSummary(
            @RequestAttribute SysSite site,
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<VisitStatistics> statisticsList = visitStatisticsService.getStatistics(
                    site.getId(), VisitStatisticsService.DIMENSION_DAY, startDate, endDate);
            
            long totalPv = 0L;
            long totalUv = 0L;
            long totalIp = 0L;
            long maxPv = 0L;
            long maxUv = 0L;
            Date maxPvDate = null;
            Date maxUvDate = null;
            
            for (VisitStatistics stats : statisticsList) {
                long pv = null != stats.getPv() ? stats.getPv() : 0L;
                long uv = null != stats.getUv() ? stats.getUv() : 0L;
                long ip = null != stats.getIpviews() ? stats.getIpviews() : 0L;
                
                totalPv += pv;
                totalUv += uv;
                totalIp += ip;
                
                if (pv > maxPv) {
                    maxPv = pv;
                    maxPvDate = stats.getDate();
                }
                if (uv > maxUv) {
                    maxUv = uv;
                    maxUvDate = stats.getDate();
                }
            }
            
            result.put("success", true);
            result.put("totalPv", totalPv);
            result.put("totalUv", totalUv);
            result.put("totalIp", totalIp);
            result.put("maxPv", maxPv);
            result.put("maxUv", maxUv);
            result.put("maxPvDate", null != maxPvDate ? DATE_FORMAT_DAY.format(maxPvDate) : null);
            result.put("maxUvDate", null != maxUvDate ? DATE_FORMAT_DAY.format(maxUvDate) : null);
            result.put("dayCount", statisticsList.size());
            
            double avgPv = statisticsList.size() > 0 ? (double) totalPv / statisticsList.size() : 0;
            double avgUv = statisticsList.size() > 0 ? (double) totalUv / statisticsList.size() : 0;
            result.put("avgPv", Math.round(avgPv));
            result.put("avgUv", Math.round(avgUv));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return result;
    }

    private SimpleDateFormat getDateFormat(String dimension) {
        if (VisitStatisticsService.DIMENSION_MONTH.equals(dimension)) {
            return DATE_FORMAT_MONTH;
        } else if (VisitStatisticsService.DIMENSION_WEEK.equals(dimension)) {
            return DATE_FORMAT_WEEK;
        }
        return DATE_FORMAT_DAY;
    }
}
