package com.david.ssv.repository;

import com.david.ssv.entity.ApiUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiUserRepository extends JpaRepository<ApiUser, Long> {
    Optional<ApiUser> findByUsername(String username);
}
