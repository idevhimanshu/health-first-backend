package com.healthfirst.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthfirst.dto.responses.ApiResponse;
import com.healthfirst.repository.FavoriteDoctorRepository;
import com.healthfirst.service.FavoriteDoctorService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
public class FavoriteDoctorController {
	
	
	private final FavoriteDoctorService favoriteDoctorService;
	
	
	@PostMapping("/{doctorId}/toggle")
	public ApiResponse<Boolean> toggleFavorite(@PathVariable Long doctorId, @AuthenticationPrincipal UserDetails currentUser){
		return favoriteDoctorService.toggleFavorite(doctorId, currentUser);
	}
}
