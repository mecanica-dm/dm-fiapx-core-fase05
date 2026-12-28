package com.fiapx.core.user.adapter.out.repository;

import com.fiapx.core.user.domain.model.User;
import com.fiapx.core.user.domain.repository.UserDomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, UserDomainRepository {
}
