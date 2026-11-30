package com.healthfirst.service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import com.healthfirst.dto.requests.DoctorProfileRequestDto;
import com.healthfirst.dto.responses.ApiResponse;
import com.healthfirst.dto.responses.DoctorProfileResponseDto;
import com.healthfirst.dto.responses.DoctorSummaryDto;
import com.healthfirst.entity.DoctorEntity;
import com.healthfirst.entity.UserEntity;
import com.healthfirst.exception.ResourceAlreadyExitisException;
import com.healthfirst.exception.ResourceNotFoundException;
import com.healthfirst.repository.DoctorRepository;
import com.healthfirst.repository.FavoriteDoctorRepository;
import com.healthfirst.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DoctorService {

	private final DoctorRepository doctorRepository;
	private final UserRepository userRepository;
	private final FavoriteDoctorRepository favoriteDoctorRepository;

	public ApiResponse<List<DoctorSummaryDto>> getAllDoctorList(Long userId) {
		List<DoctorEntity> doctorList = doctorRepository.findAll();

		Set<Long> favoriteDoctorIds = (userId != null)
	            ? new HashSet<>(favoriteDoctorRepository.findFavoriteDoctorIdsByUserId(userId))
	            : Collections.emptySet();
		
		
		List<DoctorSummaryDto> dtoList = doctorList.stream()
				.map(doctor ->  new DoctorSummaryDto(doctor.getId(), doctor.getUser().getName(), doctor.getUser().getGender(), doctor.getUser().getImage(), doctor.getSpecialization(), 0, 0, favoriteDoctorIds.contains(doctor.getId())))
				.toList();
		
		return ApiResponse.success("Success", dtoList);
	}

	public ApiResponse<List<DoctorSummaryDto>> search(String name) {
		List<DoctorEntity> doctorList = doctorRepository
				.findBySpecializationContainingIgnoreCaseOrHospitalNameContainingIgnoreCase(name, name);
		List<DoctorSummaryDto> dtoList = doctorList.stream()
				.map(doctor ->  new DoctorSummaryDto(doctor.getId(), doctor.getUser().getName(), doctor.getUser().getGender(), doctor.getUser().getImage(), doctor.getSpecialization(), 0, 0, false))
				.toList();
		return ApiResponse.success("Success", dtoList);
	}

	public ApiResponse<DoctorProfileResponseDto> createDoctorProfile(long userId,
			DoctorProfileRequestDto request) {
	
		UserEntity userEntity = userRepository.findById(userId)
				.orElseThrow(() -> new UsernameNotFoundException("User is not register with us"));

		if (userEntity.getRole() != "ROLE_DOCTOR") {
			throw new AccessDeniedException("Only doctor can access this resource");
		}

		if (doctorRepository.existsByUser_Id(userEntity.getId())) {
			throw new ResourceAlreadyExitisException("This account profile is already created");
		}

		DoctorEntity doctorEntity = DoctorEntity.builder().specialization(request.getSpecialization())
				.qualification(request.getSpecialization()).licenseNumber(request.getLicenseNumber())
				.experienceyear(request.getExperienceyear()).hospitalName(request.getHospitalName())
				.consultantFee(request.getConsultantFee()).address(request.getAddress()).bio(request.getBio())
				.city(request.getCity()).user(userEntity).build();

		DoctorEntity responseEntity = doctorRepository.save(doctorEntity);

		DoctorProfileResponseDto responseDto = DoctorProfileResponseDto.builder()
				.name(responseEntity.getUser().getName()).gender(responseEntity.getUser().getGender())
				.specialization(responseEntity.getSpecialization()).qualification(responseEntity.getQualification())
				.licenseNumber(responseEntity.getLicenseNumber()).experienceyear(responseEntity.getExperienceyear())
				.consultantFee(responseEntity.getConsultantFee()).hospitalName(responseEntity.getHospitalName())
				.address(responseEntity.getAddress()).city(responseEntity.getCity()).bio(responseEntity.getBio())
				.build();

		return ApiResponse.success("Profile Created Successfully", responseDto);

	}
	
	public ApiResponse<DoctorProfileResponseDto> getDoctorDetails(long id){
		DoctorEntity doctorEntity = doctorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("This is doctor id is register with us anymore."));
		DoctorProfileResponseDto responseDto = DoctorProfileResponseDto.builder()
				.gender(doctorEntity.getGender())
				.address(doctorEntity.getAddress())
				.bio(doctorEntity.getBio())
				.city(doctorEntity.getCity())
				.consultantFee(doctorEntity.getConsultantFee())
				.experienceyear(doctorEntity.getExperienceyear())
				.hospitalName(doctorEntity.getHospitalName())
				.image(doctorEntity.getUser().getImage())
				.name(doctorEntity.getUser().getName())
				.specialization(doctorEntity.getSpecialization())
				.qualification(doctorEntity.getQualification())
				.licenseNumber(doctorEntity.getLicenseNumber())
				.build();
		return ApiResponse.success("Success", responseDto);
	}

}
