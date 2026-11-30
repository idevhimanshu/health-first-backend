package com.healthfirst.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthfirst.entity.FavoriteDoctors;

@Repository
public interface FavoriteDoctorRepository extends JpaRepository<FavoriteDoctors, Long> {
   Optional<FavoriteDoctors> findByUserIdAndDoctorId(long userId, long doctorId);
   
   @Query("SELECT fav.doctor.id FROM FavoriteDoctors fav WHERE fav.user.id = :userId")
   List<Long> findFavoriteDoctorIdsByUserId(@Param("userId") long userId);


}
