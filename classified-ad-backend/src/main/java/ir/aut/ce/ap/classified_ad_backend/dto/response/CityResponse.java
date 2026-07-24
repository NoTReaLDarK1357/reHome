package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.CityEntity;

public class CityResponse {

    private Long id;
    private String name;
    private String province;

    public CityResponse(CityEntity entity) {
        this.id = entity.getId();
        this.name = entity.getName();
        this.province = entity.getProvince();
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
}