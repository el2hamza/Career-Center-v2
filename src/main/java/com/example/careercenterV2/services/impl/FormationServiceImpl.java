package com.example.careercenterV2.services.impl;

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
import com.example.careercenterV2.services.FormationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class FormationServiceImpl implements FormationService {

    private final FormationRepository formationRepository;
    private final StudentRepository studentRepository;
    private final FormationMapper formationMapper;
    private final MessageSource messageSource;


    @Override
    public FormationResponse addFormation(AddFormationRequest formationRequest) {
        //utiliser le token pour recuperer le student
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound(
                        messageSource.getMessage("Student.not.found", null, LocaleContextHolder.getLocale())
                ));

        //check if formation exist by diplome obtenue
        Optional<Formation> formationOptional= formationRepository.findByDiplomeObtenueAndStudent(formationRequest.getDiplomeObtenue(),student);
        if(formationOptional.isPresent()) {
            String errorMessage = messageSource.getMessage("Formation.diplome.AlreadyExists", null, LocaleContextHolder.getLocale());
            throw new ResourceAlreadyExistsException(errorMessage);
        }
        Formation formation = formationMapper.requestToEntity(formationRequest);
        formation.setStudent(student);
        formationRepository.save(formation);


        return formationMapper.entityToResponse(formation);

    }


    @Override
    public FormationResponse editFormation(EditFormationRequest request, long id) {
        Formation formation = formationRepository.findById(id).orElseThrow(()->new ResourceNotFound(messageSource.getMessage("Formation.not.found",null, Locale.getDefault())));
        formationMapper.updateEntity(request,formation);
        return formationMapper.entityToResponse(formationRepository.save(formation));
    }

    @Override
    public void deleteFormation(long id) {
        if(!formationRepository.existsById(id))
            throw new ResourceNotFound(messageSource.getMessage("Formation.not.found",null, Locale.getDefault()));
        formationRepository.deleteById(id);
    }

    @Override
    public List<FormationResponse> getAllFormations(){
        return formationRepository.findAll()
                .stream()
                .map(formationMapper::entityToResponse)
                .collect(Collectors.toList());
    }




}
