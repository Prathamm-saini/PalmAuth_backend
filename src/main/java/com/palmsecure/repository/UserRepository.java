package com.palmsecure.repository;

import com.palmsecure.entity.EnrolledUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<EnrolledUserEntity, String> {
}
