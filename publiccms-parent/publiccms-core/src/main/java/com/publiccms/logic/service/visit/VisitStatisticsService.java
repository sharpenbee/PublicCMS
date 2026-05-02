package com.publiccms.logic.service.visit;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.publiccms.common.tools.CommonUtils;
import com.publiccms.entities.visit.VisitDay;
import com.publiccms.entities.visit.VisitSession;
import com.publiccms.logic.service.IpRegionService;
import com.publiccms.views.pojo.entities.IpRegion;
import com.publiccms.views.pojo.entities.VisitRegionStatistics;
import com.publiccms.views.pojo.entities.VisitStatistics;

import jakarta.annotation.Resource;

@Service
@Transactional
public class VisitStatisticsService {

    public static final String DIMENSION_DAY = "day";
    public static final String DIMENSION_WEEK = "week";
    public static final String DIMENSION_MONTH = "month";

    @Resource
    private VisitDayService visitDayService;

    @Resource
    private VisitSessionService visitSessionService;

    @Resource
    private Optional<IpRegionService> ipRegionService;

    @Transactional(readOnly = true)
    public List<VisitStatistics> getStatistics(short siteId, String dimension, Date startDate, Date endDate) {
        if (CommonUtils.empty(dimension)) {
            dimension = DIMENSION_DAY;
        }

        Date now = CommonUtils.getDate();
        if (null == endDate) {
            endDate = now;
        }
        if (null == startDate) {
            startDate = getDefaultStartDate(dimension, now);
        }

        List<VisitDay> dayList = getAllVisitDays(siteId, startDate, endDate);
        
        List<VisitStatistics> resultList = aggregateByDimension(dayList, dimension);

        return fillMissingDates(resultList, dimension, startDate, endDate);
    }

    @SuppressWarnings("unchecked")
    private List<VisitDay> getAllVisitDays(short siteId, Date startDate, Date endDate) {
        com.publiccms.common.handler.PageHandler pageHandler = visitDayService.getPage(
                siteId, startDate, endDate, false, 1, Integer.MAX_VALUE);
        return (List<VisitDay>) pageHandler.getList();
    }

    private List<VisitStatistics> aggregateByDimension(List<VisitDay> dayList, String dimension) {
        Map<String, VisitStatistics> periodMap = new HashMap<>();
        int calendarField = getCalendarField(dimension);

        for (VisitDay day : dayList) {
            Date visitDate = day.getId().getVisitDate();
            String periodKey = getPeriodKey(visitDate, calendarField);
            Date periodStartDate = getPeriodStartDate(visitDate, calendarField);

            VisitStatistics stats = periodMap.get(periodKey);
            if (null == stats) {
                stats = new VisitStatistics(periodStartDate, 0L, 0L, 0L);
                periodMap.put(periodKey, stats);
            }
            stats.setPv(stats.getPv() + day.getPv());
            stats.setUv(stats.getUv() + (null != day.getUv() ? day.getUv() : 0L));
            stats.setIpviews(stats.getIpviews() + (null != day.getIpviews() ? day.getIpviews() : 0L));
        }

        return new ArrayList<>(periodMap.values());
    }

    private String getPeriodKey(Date date, int calendarField) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        
        if (calendarField == Calendar.WEEK_OF_YEAR) {
            int year = cal.get(Calendar.YEAR);
            int week = cal.get(Calendar.WEEK_OF_YEAR);
            return year + "-W" + week;
        } else if (calendarField == Calendar.MONTH) {
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH) + 1;
            return year + "-" + String.format("%02d", month);
        }
        return DateUtils.truncate(date, Calendar.DAY_OF_MONTH).getTime() + "";
    }

    private Date getPeriodStartDate(Date date, int calendarField) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        
        if (calendarField == Calendar.WEEK_OF_YEAR) {
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        } else if (calendarField == Calendar.MONTH) {
            cal.set(Calendar.DAY_OF_MONTH, 1);
        }
        
        return DateUtils.truncate(cal.getTime(), Calendar.DAY_OF_MONTH);
    }

    private Date getDefaultStartDate(String dimension, Date now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        
        switch (dimension) {
            case DIMENSION_WEEK:
                cal.add(Calendar.WEEK_OF_YEAR, -4);
                break;
            case DIMENSION_MONTH:
                cal.add(Calendar.MONTH, -3);
                break;
            case DIMENSION_DAY:
            default:
                cal.add(Calendar.DAY_OF_MONTH, -7);
                break;
        }
        
        return DateUtils.truncate(cal.getTime(), Calendar.DAY_OF_MONTH);
    }

    private List<VisitStatistics> fillMissingDates(List<VisitStatistics> statistics, String dimension, Date startDate, Date endDate) {
        Map<Long, VisitStatistics> statsMap = new HashMap<>();
        for (VisitStatistics stat : statistics) {
            statsMap.put(stat.getDate().getTime(), stat);
        }

        List<VisitStatistics> result = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.setTime(startDate);

        int calendarField = getCalendarField(dimension);

        while (!cal.getTime().after(endDate)) {
            Date currentDate = cal.getTime();
            VisitStatistics stat = statsMap.get(currentDate.getTime());
            
            if (null == stat) {
                stat = new VisitStatistics(currentDate, 0L, 0L, 0L);
            }
            
            result.add(stat);
            cal.add(calendarField, 1);
        }

        result.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return result;
    }

    private int getCalendarField(String dimension) {
        switch (dimension) {
            case DIMENSION_WEEK:
                return Calendar.WEEK_OF_YEAR;
            case DIMENSION_MONTH:
                return Calendar.MONTH;
            case DIMENSION_DAY:
            default:
                return Calendar.DAY_OF_MONTH;
        }
    }

    @Transactional(readOnly = true)
    public List<VisitRegionStatistics> getRegionStatistics(short siteId, Date startDate, Date endDate, int topN) {
        if (null == endDate) {
            endDate = CommonUtils.getDate();
        }
        if (null == startDate) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(endDate);
            cal.add(Calendar.DAY_OF_MONTH, -7);
            startDate = DateUtils.truncate(cal.getTime(), Calendar.DAY_OF_MONTH);
        }

        com.publiccms.common.handler.PageHandler pageHandler = visitSessionService.getPage(
                siteId, null, null, startDate, endDate, null, null, Integer.MAX_VALUE);
        
        @SuppressWarnings("unchecked")
        List<VisitSession> sessionList = (List<VisitSession>) pageHandler.getList();

        Map<String, VisitRegionStatistics> regionMap = new HashMap<>();
        Map<String, IpRegion> ipCache = new HashMap<>();

        for (VisitSession session : sessionList) {
            String ip = session.getIp();
            if (CommonUtils.notEmpty(ip)) {
                IpRegion ipRegion = ipCache.get(ip);
                if (null == ipRegion && ipRegionService.isPresent()) {
                    ipRegion = ipRegionService.get().getIpRegion(ip);
                    ipCache.put(ip, ipRegion);
                }

                String regionKey = buildRegionKey(ipRegion);
                VisitRegionStatistics stats = regionMap.get(regionKey);
                if (null == stats) {
                    stats = new VisitRegionStatistics(
                            null != ipRegion ? ipRegion.getCountry() : null,
                            null != ipRegion ? ipRegion.getProvince() : null,
                            null != ipRegion ? ipRegion.getCity() : null,
                            0L, 0L, 0L
                    );
                    regionMap.put(regionKey, stats);
                }
                stats.setPv(stats.getPv() + session.getPv());
                stats.setUv(stats.getUv() + 1L);
                stats.setIpCount(stats.getIpCount() + 1L);
            }
        }

        List<VisitRegionStatistics> result = new ArrayList<>(regionMap.values());
        result.sort((a, b) -> Long.compare(b.getPv(), a.getPv()));

        if (topN > 0 && result.size() > topN) {
            return result.subList(0, topN);
        }

        return result;
    }

    private String buildRegionKey(IpRegion ipRegion) {
        if (null == ipRegion) {
            return "unknown";
        }
        StringBuilder sb = new StringBuilder();
        if (CommonUtils.notEmpty(ipRegion.getCountry())) {
            sb.append(ipRegion.getCountry());
        }
        if (CommonUtils.notEmpty(ipRegion.getProvince())) {
            if (sb.length() > 0) {
                sb.append("|");
            }
            sb.append(ipRegion.getProvince());
        }
        if (CommonUtils.notEmpty(ipRegion.getCity())) {
            if (sb.length() > 0) {
                sb.append("|");
            }
            sb.append(ipRegion.getCity());
        }
        return sb.length() > 0 ? sb.toString() : "unknown";
    }
}
