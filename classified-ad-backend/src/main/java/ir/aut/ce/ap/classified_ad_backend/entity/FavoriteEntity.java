package ir.aut.ce.ap.classified_ad_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "favorites")
public class FavoriteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advertisement_id", nullable = false)
    private AdvertisementEntity advertisement;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public FavoriteEntity() {}

    public FavoriteEntity(UserEntity user, AdvertisementEntity advertisement) {
        this.user = user;
        this.advertisement = advertisement;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }

    public AdvertisementEntity getAdvertisement() { return advertisement; }
    public void setAdvertisement(AdvertisementEntity advertisement) { this.advertisement = advertisement; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}