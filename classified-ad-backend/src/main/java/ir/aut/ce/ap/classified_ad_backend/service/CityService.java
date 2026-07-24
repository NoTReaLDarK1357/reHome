package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.CityRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.CityResponse;

import java.util.List;

public interface CityService {

    CityResponse createCity(CityRequest request);

    CityResponse getCityById(Long id);

    CityResponse getCityByName(String name);

    List<CityResponse> getAllCities();

    CityResponse updateCity(Long id, CityRequest request);

    void deleteCity(Long id);
}