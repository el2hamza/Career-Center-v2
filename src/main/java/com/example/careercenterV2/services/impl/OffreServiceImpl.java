package com.example.careercenterV2.services.impl;

import com.example.careercenterV2.entities.Company;
import com.example.careercenterV2.entities.Offre;
import com.example.careercenterV2.exceptions.ResourceAlreadyExistsException;
import com.example.careercenterV2.exceptions.ResourceNotFound;
import com.example.careercenterV2.mappers.OffreMapper;
import com.example.careercenterV2.models.requests.add.AddOffreRequest;
import com.example.careercenterV2.models.requests.edit.EditOffreRequest;
import com.example.careercenterV2.models.responses.OffreResponse;
import com.example.careercenterV2.repositories.CompanyRepository;
import com.example.careercenterV2.repositories.OffreRepository;
import com.example.careercenterV2.services.OffreService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OffreServiceImpl implements OffreService {

    private final OffreRepository offreRepository;
    private final OffreMapper offreMapper;
    private final MessageSource messageSource;
    private final CompanyRepository companyRepository;

    @Override
    public List<OffreResponse> getAllOffre() {
        return offreRepository.findAll()
                .stream()
                .map(offreMapper::entityToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OffreResponse addOffre(AddOffreRequest addOffreRequest) {
        // utiliser token pour recuperer company
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName() ;

        Company company = companyRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFound(messageSource.getMessage("company.not.found",null, Locale.getDefault())));
        if(offreRepository.findByReference(addOffreRequest.getReference()).isPresent()){
            String errorMessage = messageSource.getMessage("Offre.reference.AlreadyExists", null, LocaleContextHolder.getLocale());
            throw new ResourceAlreadyExistsException(errorMessage);
        }
        Offre offre = offreMapper.requestToEntity(addOffreRequest);
        offre.setCompany(company);
        offreRepository.save(offre);
        return offreMapper.entityToResponse(offre);
    }

    @Override
    public OffreResponse editOffre(EditOffreRequest request, long id) {
        Offre offre = offreRepository.findById(id).orElseThrow(()->new ResourceNotFound(messageSource.getMessage("Offer.not.found",null, Locale.getDefault())));
        offreMapper.updateEntity(request, offre);
        return offreMapper.entityToResponse(offreRepository.save(offre));
    }

    @Override
    public void deleteOffre(long id) {
        if (!offreRepository.existsById(id)) {
            throw new ResourceNotFound(messageSource.getMessage("Offer.not.found",null, Locale.getDefault()));
        }
        offreRepository.deleteById(id);
    }

    @Override
    public List<OffreResponse> getOffreByType(String type) {
        return offreRepository.findByType(type)
                .stream()
                .map(offreMapper::entityToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OffreResponse> getOffreBySecteur(String secteur) {
        return offreRepository.findBySecteur(secteur)
                .stream()
                .map(offreMapper::entityToResponse)
                .collect(Collectors.toList());

    }

    @Override
    public List<OffreResponse> getExpiredOffres() {
        return offreRepository.findByDateClotureBefore(new Date())
                .stream()
                .map(offreMapper::entityToResponse)
                .collect(Collectors.toList());

    }

    @Override
    public List<OffreResponse> getOffresByCompany(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName() ;

        Company company = companyRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFound(messageSource.getMessage("company.not.found",null, Locale.getDefault())));
        return offreRepository.findOffresByCompany(company)
                .stream()
                .map(offreMapper::entityToResponse)
                .collect(Collectors.toList());
    }


}
