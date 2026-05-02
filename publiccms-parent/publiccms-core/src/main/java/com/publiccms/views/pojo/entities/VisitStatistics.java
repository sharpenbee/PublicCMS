package com.publiccms.views.pojo.entities;

import java.util.Date;

public class VisitStatistics implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private Date date;
    private Long pv;
    private Long uv;
    private Long ipviews;

    public VisitStatistics() {
    }

    public VisitStatistics(Date date, Long pv, Long uv, Long ipviews) {
        this.date = date;
        this.pv = pv;
        this.uv = uv;
        this.ipviews = ipviews;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Long getPv() {
        return pv;
    }

    public void setPv(Long pv) {
        this.pv = pv;
    }

    public Long getUv() {
        return uv;
    }

    public void setUv(Long uv) {
        this.uv = uv;
    }

    public Long getIpviews() {
        return ipviews;
    }

    public void setIpviews(Long ipviews) {
        this.ipviews = ipviews;
    }
}
