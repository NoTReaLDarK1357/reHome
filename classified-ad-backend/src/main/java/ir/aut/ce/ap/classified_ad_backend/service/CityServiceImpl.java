package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.CityRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.CityResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.CityEntity;
import ir.aut.ce.ap.classified_ad_backend.exception.DuplicateException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.CityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;

    public CityServiceImpl(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    @Override
    @Transactional
    public CityResponse createCity(CityRequest request) {
        // حالا "tehran" و "TEHRAN" تکراری محسوب می‌شوند
        if (cityRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateException("City with name '" + request.getName() + "' already exists");
        }

        CityEntity city = new CityEntity();
        city.setName(request.getName());
        city.setProvince(request.getProvince());

        CityEntity saved = cityRepository.save(city);
        return new CityResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CityResponse getCityById(Long id) {
        CityEntity city = cityRepository.findById(id)
                .orElseThrow(() -> new ValidationException("City not found with id: " + id));
        return new CityResponse(city);
    }

    @Override
    @Transactional(readOnly = true)
    public CityResponse getCityByName(String name) {
        // جستجو بدون حساسیت به بزرگ/کوچک بودن حروف
        CityEntity city = cityRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ValidationException("City not found with name: " + name));
        return new CityResponse(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CityResponse> getAllCities() {
        return cityRepository.findAll().stream()
                .map(CityResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CityResponse updateCity(Long id, CityRequest request) {
        CityEntity city = cityRepository.findById(id)
                .orElseThrow(() -> new ValidationException("City not found with id: " + id));

        // اگر نام تغییر کرده و نام جدید تکراری است (بدون حساسیت به حروف)
        if (!city.getName().equalsIgnoreCase(request.getName())
                && cityRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateException("City with name '" + request.getName() + "' already exists");
        }

        city.setName(request.getName());
        city.setProvince(request.getProvince());

        CityEntity updated = cityRepository.save(city);
        return new CityResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCity(Long id) {
        if (!cityRepository.existsById(id)) {
            throw new ValidationException("City not found with id: " + id);
        }
        cityRepository.deleteById(id);
    }
}