package com.healthfirst.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import com.healthfirst.dto.responses.ApiResponse;
import com.healthfirst.entity.DoctorEntity;
import com.healthfirst.entity.FavoriteDoctors;
import com.healthfirst.entity.UserEntity;
import com.healthfirst.exception.ResourceNotFoundException;
import com.healthfirst.repository.DoctorRepository;
import com.healthfirst.repository.FavoriteDoctorRepository;
import com.healthfirst.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class FavoriteDoctorService {
	
	private final FavoriteDoctorRepository favoriteDoctorRepository;
	private final UserRepository userRepository;
	private final DoctorRepository doctorRepository;
	
	public ApiResponse<Boolean> toggleFavorite(@PathVariable long doctorId, UserDetails user){
		
		UserEntity userEntity = userRepository.findByEmail(user.getUsername()).orElseThrow(() -> new ResourceNotFoundException("This user is not register with us"));
		DoctorEntity doctorEntity = doctorRepository.findById(doctorId).orElseThrow(() -> new ResourceNotFoundException("This doctor is not register with us"));
		Optional<FavoriteDoctors> exiting = favoriteDoctorRepository.findByUserIdAndDoctorId(userEntity.getId(), doctorId);
		if (exiting.isPresent()) {
			favoriteDoctorRepository.delete(exiting.get());
			return ApiResponse.success("success", false );
		}
		
		FavoriteDoctors favoriteDoctors = new FavoriteDoctors();
		favoriteDoctors.setDoctor(doctorEntity);
		favoriteDoctors.setUser(userEntity);
		favoriteDoctorRepository.save(favoriteDoctors);
		
		return ApiResponse.success("success", true);
	}
	
}
