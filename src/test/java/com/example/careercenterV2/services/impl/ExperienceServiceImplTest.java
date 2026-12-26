package com.example.careercenterV2.services.impl;


import static org.mockito.ArgumentMatchers.any;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.careercenterV2.entities.Experience;
import com.example.careercenterV2.entities.Student;
import com.example.careercenterV2.exceptions.ResourceNotFound;
import com.example.careercenterV2.mappers.ExperienceMapper;
import com.example.careercenterV2.models.requests.add.AddExperienceRequest;
import com.example.careercenterV2.models.requests.edit.EditExperienceRequest;
import com.example.careercenterV2.models.responses.ExperienceResponse;
import com.example.careercenterV2.repositories.ExperienceRepository;
import com.example.careercenterV2.repositories.StudentRepository;

@ExtendWith(MockitoExtension.class)
public class ExperienceServiceImplTest {
	
	private  static final String STUDENT_MAIL = "student@example.org";
	
	@Mock
	private ExperienceRepository experienceRepository  ;
	@Mock
	private StudentRepository studentRepository ;
	@Mock
	private ExperienceMapper experienceMapper ;
	@Mock
	private MessageSource messageSource  ;
	
	@InjectMocks
	private ExperienceServiceImpl experienceService ;
	
	@AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
	
	private AddExperienceRequest createRequestForConnectedStudent() {
		SecurityContext context =  SecurityContextHolder.createEmptyContext();
		context.setAuthentication(new UsernamePasswordAuthenticationToken(STUDENT_MAIL,null,List.of()));
		SecurityContextHolder.setContext(context);
		AddExperienceRequest request = new AddExperienceRequest() ;
		return  request ;
		
	}
	
	@Test
	void addExperienceForConnectedStudent() {
		AddExperienceRequest request = createRequestForConnectedStudent() ;
		Student student = new Student()  ;
		Experience experience = new Experience() ;
		
		ExperienceResponse response = ExperienceResponse.builder().id(7L).build();
		when(studentRepository.findByEmail(STUDENT_MAIL)).thenReturn(Optional.of(student));
		when(experienceMapper.requestToEntity(request)).thenReturn(experience) ;
		when(experienceMapper.entityToResponse(experience)).thenReturn(response) ;
		
		ExperienceResponse result = experienceService.addExperience(request)  ;
		
		assertSame(result,response);
		assertSame(student,experience.getStudent()) ;
		
		verify(experienceRepository).save(experience) ;
		
	}
	
	@Test
	void  rejectUnknownStudent() {
		AddExperienceRequest request =  createRequestForConnectedStudent()  ;
		when(studentRepository.findByEmail(STUDENT_MAIL)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFound.class, () -> experienceService.addExperience(request));
		verifyNoInteractions(experienceRepository,experienceMapper) ;
	}
	
	@Test
	void updateExperience() {
		EditExperienceRequest request = new  EditExperienceRequest() ;
		Experience experience  = new Experience();
		ExperienceResponse response = ExperienceResponse.builder().id(7L).build();
		
		when(experienceRepository.findById(7L)).thenReturn(Optional.of(experience));
		when(experienceRepository.save(experience)).thenReturn(experience)  ;
		when(experienceMapper.entityToResponse(experience)).thenReturn(response);
		
		assertSame(response, experienceService.editExperience(request,7L));
		verify(experienceMapper).updateEntity(request, experience);
		verify(experienceRepository).save(experience);
		
	}

}
