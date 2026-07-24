package ir.aut.ce.ap.classified_ad_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cities")
public class CityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "City name is mandatory")
    @Size(min = 2, max = 50, message = "City name must be between 2 and 50 characters")
    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    @Column(name = "province", length = 50)
    private String province; // اختیاری

    // Constructors
    public CityEntity() {}

    public CityEntity(String name, String province) {
        this.name = name;
        this.province = province;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
}