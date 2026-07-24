package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUserNameAndStatusNot(String userName, UserStatusEnum status);

    Optional<UserEntity> findByPhoneAndStatusNot(String phone, UserStatusEnum status);

    boolean existsByUserNameAndStatusNot(String userName, UserStatusEnum status);

    boolean existsByPhoneAndStatusNot(String phone, UserStatusEnum status);

    List<UserEntity> findAllByStatusNot(UserStatusEnum status);

    Optional<UserEntity> findByEmailAndStatusNot(String email, UserStatusEnum status);

    boolean existsByEmailAndStatusNot(String email, UserStatusEnum status);

}
