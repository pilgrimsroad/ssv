package com.david.ssv.service;

import com.david.ssv.dto.ApiUserRegisterRequest;
import com.david.ssv.dto.ApiUserResponse;
import com.david.ssv.entity.ApiUser;
import com.david.ssv.exception.UserAlreadyExistsException;
import com.david.ssv.repository.ApiUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Objects;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ApiUserService {

    private final ApiUserRepository apiUserRepository;
    private final PasswordEncoder passwordEncoder;

    public ApiUserService(ApiUserRepository apiUserRepository, PasswordEncoder passwordEncoder) {
        this.apiUserRepository = apiUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(ApiUserRegisterRequest request) {
        if (apiUserRepository.findByUsername(request.getId()).isPresent()) {
            throw new UserAlreadyExistsException("이미 등록된 사용자입니다.");
        }

        ApiUser user = new ApiUser(
            request.getId(),
            passwordEncoder.encode(request.getPassword()),
            "ROLE_USER"
        );
        apiUserRepository.save(user);
    }

    public Page<ApiUserResponse> getUsers(Pageable pageable) {
        Pageable safePageable = Objects.requireNonNull(pageable, "pageable must not be null");
        return apiUserRepository.findAll(safePageable)
            .map(user -> new ApiUserResponse(user.getUsername(), user.getRole()));
    }
}
