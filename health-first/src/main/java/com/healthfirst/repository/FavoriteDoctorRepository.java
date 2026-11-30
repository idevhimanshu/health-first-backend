package com.healthfirst.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.healthfirst.entity.FavoriteDoctors;

@Repository
public interface FavoriteDoctorRepository extends JpaRepository<FavoriteDoctors, Long> {
   Optional<FavoriteDoctors> findByUserIdAndDoctorId(long userId, long doctorId);

}
