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

import com.example.careercenterV2.entities.Formation;
import com.example.careercenterV2.entities.Student;
import com.example.careercenterV2.exceptions.ResourceAlreadyExistsException;
import com.example.careercenterV2.exceptions.ResourceNotFound;
import com.example.careercenterV2.mappers.FormationMapper;
import com.example.careercenterV2.models.requests.add.AddFormationRequest;
import com.example.careercenterV2.models.requests.edit.EditFormationRequest;
import com.example.careercenterV2.models.responses.FormationResponse;
import com.example.careercenterV2.repositories.FormationRepository;
import com.example.careercenterV2.repositories.StudentRepository;


@ExtendWith(MockitoExtension.class)
public class FormationServiceImplTest {
	
	private  static final String STUDENT_MAIL = "student@example.org";
	
	@Mock
	private FormationRepository formationRepository ;
	@Mock
	private StudentRepository studentRepository ;
	@Mock
	private FormationMapper formationMapper ;
	@Mock
    private MessageSource messageSource;
	
	@InjectMocks
	private FormationServiceImpl formationService;
	
	@AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
	
	//--  Creer un SecurityContext vide et remplacer UsernamePasswordAuthenticationToken avec STUDENT_MAIL
	
	 private AddFormationRequest createRequestForConnectedStudent() {
	        SecurityContext context = SecurityContextHolder.createEmptyContext();
	        context.setAuthentication(new UsernamePasswordAuthenticationToken(STUDENT_MAIL, null, List.of()));
	        SecurityContextHolder.setContext(context);
	        AddFormationRequest request = new AddFormationRequest();
	        request.setDiplomeObtenue("Master");
	        return request;
	    }
	
	
	//-- Test ajout formation 
	 
	 //--tester add formation pour student connected
	@Test
	void addFormationForConnectedStudent() {
		
		AddFormationRequest request = createRequestForConnectedStudent();
        Student student = new Student();
        Formation formation = new Formation();
        
        FormationResponse response = FormationResponse.builder().id(7L).build();
        when(studentRepository.findByEmail(STUDENT_MAIL)).thenReturn(Optional.of(student));
        when(formationRepository.findByDiplomeObtenueAndStudent("Master", student))
            .thenReturn(Optional.empty());
        when(formationMapper.requestToEntity(request)).thenReturn(formation);
        when(formationMapper.entityToResponse(formation)).thenReturn(response);

        FormationResponse result = formationService.addFormation(request);

        assertSame(response, result);
        assertSame(student, formation.getStudent());
        verify(formationRepository).save(formation);
		
	}
	
	//--tester reject du student inconnu avant add formation
	
	 @Test
	 void rejectUnknownStudent() {
		 AddFormationRequest request = createRequestForConnectedStudent();
		 
	     when(studentRepository.findByEmail(STUDENT_MAIL)).thenReturn(Optional.empty());
	     assertThrows(ResourceNotFound.class, () -> formationService.addFormation(request));
	     verifyNoInteractions(formationRepository, formationMapper);
	     
	 }
	 
	//--tester reject un diplome double avant add formation
	 @Test
	 void rejectDoubleDiplome() {
	        AddFormationRequest request = createRequestForConnectedStudent();
	        Student student = new Student();
	        
	        when(studentRepository.findByEmail(STUDENT_MAIL)).thenReturn(Optional.of(student));
	        when(formationRepository.findByDiplomeObtenueAndStudent("Master", student))
	            .thenReturn(Optional.of(new Formation()));

	        assertThrows(ResourceAlreadyExistsException.class, () -> formationService.addFormation(request));

	        verify(formationRepository).findByDiplomeObtenueAndStudent("Master", student);
	        
	        verifyNoMoreInteractions(formationRepository);
	        verifyNoInteractions(formationMapper);
	    }
	 
	 @Test
	 void updateFormation() {	 
		 EditFormationRequest request = new EditFormationRequest();
		 Formation  formation =  new Formation() ;
		 FormationResponse response = FormationResponse.builder().id(7L).build() ;
		 
		 when(formationRepository.findById(7L)).thenReturn(Optional.of(formation))  ;
		 when(formationRepository.save(formation)).thenReturn(formation);
	     when(formationMapper.entityToResponse(formation)).thenReturn(response);

	     assertSame(response, formationService.editFormation(request, 7L));

	     verify(formationMapper).updateEntity(request, formation);
	     verify(formationRepository).save(formation);
		 
	 }
	 
	 @Test
	 void  updateFailedUnknownFormation() {	 
		 when(formationRepository.findById(7L)).thenReturn(Optional.empty()) ;
		 EditFormationRequest request = new EditFormationRequest() ;
		 assertThrows(ResourceNotFound.class, () -> formationService.editFormation(request, 7L));
		 
		 verifyNoMoreInteractions(formationRepository);
		 verifyNoInteractions(formationMapper) ;
		 
	 }
	 
	 @Test 
	 void deleteFormation() {
		 when(formationRepository.existsById(7L)).thenReturn(true);
		 formationService.deleteFormation(7L);
		 verify(formationRepository).deleteById(7L);
	 }
	 
	 @Test
	 void  deleteFormationMissing() {
		 when(formationRepository.existsById(7L)).thenReturn(false);
		 assertThrows(ResourceNotFound.class,  () -> formationService.deleteFormation(7L));
		 verify(formationRepository).existsById(7L);
		 verifyNoMoreInteractions(formationRepository);
	 }
	 
	 @Test
	 void returnAllFormations() {
		 Formation firstFormation = Formation.builder().id(7L).build();
	     Formation secondFormation = Formation.builder().id(8L).build();
	        
	     FormationResponse firstResponse = FormationResponse.builder().id(7L).build();
	     FormationResponse secondResponse = FormationResponse.builder().id(8L).build();
	        
	     when(formationRepository.findAll()).thenReturn(List.of(firstFormation, secondFormation));
	     when(formationMapper.entityToResponse(firstFormation)).thenReturn(firstResponse);
	     when(formationMapper.entityToResponse(secondFormation)).thenReturn(secondResponse);

	     assertEquals(List.of(firstResponse, secondResponse), formationService.getAllFormations());
	    }
	 
	 @Test
	 void returnEmptyList() {
		 when(formationRepository.findAll()).thenReturn(List.of());
		 assertTrue(formationService.getAllFormations().isEmpty());
	     verifyNoInteractions(formationMapper);
	    }
	 
	 
}
