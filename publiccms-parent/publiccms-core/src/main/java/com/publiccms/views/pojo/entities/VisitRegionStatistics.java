package com.publiccms.views.pojo.entities;

public class VisitRegionStatistics implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private String country;
    private String province;
    private String city;
    private Long pv;
    private Long uv;
    private Long ipCount;

    public VisitRegionStatistics() {
    }

    public VisitRegionStatistics(String country, String province, String city, Long pv, Long uv, Long ipCount) {
        this.country = country;
        this.province = province;
        this.city = city;
        this.pv = pv;
        this.uv = uv;
        this.ipCount = ipCount;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public Long getIpCount() {
        return ipCount;
    }

    public void setIpCount(Long ipCount) {
        this.ipCount = ipCount;
    }

    public String getRegionName() {
        StringBuilder sb = new StringBuilder();
        if (province != null && !province.isEmpty()) {
            sb.append(province);
        }
        if (city != null && !city.isEmpty()) {
            if (sb.length() > 0) {
                sb.append("-");
            }
            sb.append(city);
        }
        if (sb.length() == 0 && country != null) {
            sb.append(country);
        }
        return sb.length() > 0 ? sb.toString() : "未知";
    }
}
