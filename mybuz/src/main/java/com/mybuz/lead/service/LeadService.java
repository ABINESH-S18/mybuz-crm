package com.mybuz.lead.service;

import com.mybuz.lead.dto.LeadConversionRequest;
import com.mybuz.lead.dto.LeadDTO;
import com.mybuz.lead.dto.LeadProductInterestDTO;
import com.mybuz.lead.model.Lead;
import com.mybuz.lead.model.LeadProductInterest;
import com.mybuz.lead.repository.LeadRepository;
import com.mybuz.lead.repository.LeadProductInterestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeadService {
    
    @Autowired
    private LeadRepository leadRepository;
    
    @Autowired
    private LeadProductInterestRepository leadProductInterestRepository;
    
    public List<LeadDTO> findAll() {
        return leadRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<LeadDTO> findById(UUID id) {
        return leadRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<LeadDTO> search(String searchTerm) {
        return leadRepository.searchLeads(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<LeadDTO> findByStatus(String status) {
        return leadRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<LeadDTO> findByLeadSource(String leadSource) {
        return leadRepository.findByLeadSource(leadSource).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<LeadDTO> findByConverted(Boolean converted) {
        return leadRepository.findByConvertedAndDeletedAtIsNull(converted).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public LeadDTO create(LeadDTO leadDTO) {
        Lead lead = convertToEntity(leadDTO);
        lead = leadRepository.save(lead);
        return convertToDTO(lead);
    }
    
    public Optional<LeadDTO> update(UUID id, LeadDTO leadDTO) {
        return leadRepository.findByIdAndDeletedAtIsNull(id).map(lead -> {
            updateEntityFromDTO(lead, leadDTO);
            lead = leadRepository.save(lead);
            return convertToDTO(lead);
        });
    }
    
    public boolean delete(UUID id) {
        return leadRepository.findByIdAndDeletedAtIsNull(id).map(lead -> {
            lead.setDeletedAt(LocalDateTime.now());
            leadRepository.save(lead);
            return true;
        }).orElse(false);
    }
    
    public LeadDTO convertLead(UUID leadId, LeadConversionRequest conversionRequest) {
        return leadRepository.findByIdAndDeletedAtIsNull(leadId).map(lead -> {
            lead.setConverted(true);
            lead.setConvertedDate(LocalDateTime.now());
            
            if (conversionRequest.getAccountName() != null) {
                lead.setAccountName(conversionRequest.getAccountName());
            }
            
            if (conversionRequest.getOpportunityName() != null) {
                lead.setOpportunityName(conversionRequest.getOpportunityName());
            }
            
            if (conversionRequest.getOpportunityAmount() != null) {
                lead.setOpportunityAmount(conversionRequest.getOpportunityAmount());
            }
            
            // TODO: Create Contact and Opportunity via service calls
            // For now, just mark as converted
            // In a real implementation, you would:
            // 1. Call Contact Service to create contact
            // 2. Call Opportunity Service to create opportunity
            // 3. Link them together
            
            lead = leadRepository.save(lead);
            return convertToDTO(lead);
        }).orElseThrow(() -> new RuntimeException("Lead not found"));
    }
    
    private LeadDTO convertToDTO(Lead lead) {
        LeadDTO dto = new LeadDTO();
        dto.setId(lead.getId().toString());
        dto.setFirstName(lead.getFirstName());
        dto.setLastName(lead.getLastName());
        dto.setFullName(lead.getFullName());
        dto.setSalutation(lead.getSalutation());
        dto.setTitle(lead.getTitle());
        dto.setDepartment(lead.getDepartment());
        dto.setEmail1(lead.getEmail1());
        dto.setEmail2(lead.getEmail2());
        dto.setPhoneMobile(lead.getPhoneMobile());
        dto.setPhoneWork(lead.getPhoneWork());
        dto.setPhoneHome(lead.getPhoneHome());
        dto.setPhoneOther(lead.getPhoneOther());
        dto.setPhoneFax(lead.getPhoneFax());
        dto.setPrimaryAddressStreet(lead.getPrimaryAddressStreet());
        dto.setPrimaryAddressCity(lead.getPrimaryAddressCity());
        dto.setPrimaryAddressState(lead.getPrimaryAddressState());
        dto.setPrimaryAddressPostalcode(lead.getPrimaryAddressPostalcode());
        dto.setPrimaryAddressCountry(lead.getPrimaryAddressCountry());
        dto.setDescription(lead.getDescription());
        dto.setLeadSource(lead.getLeadSource());
        dto.setStatus(lead.getStatus());
        dto.setAccountName(lead.getAccountName());
        dto.setAccountDescription(lead.getAccountDescription());
        dto.setOpportunityName(lead.getOpportunityName());
        dto.setOpportunityAmount(lead.getOpportunityAmount());
        dto.setConverted(lead.getConverted());
        dto.setConvertedDate(lead.getConvertedDate());
        dto.setConvertedContactId(lead.getConvertedContactId() != null ? lead.getConvertedContactId().toString() : null);
        dto.setConvertedOpportunityId(lead.getConvertedOpportunityId() != null ? lead.getConvertedOpportunityId().toString() : null);
        dto.setAssignedUserId(lead.getAssignedUserId() != null ? lead.getAssignedUserId().toString() : null);
        dto.setCreatedAt(lead.getCreatedAt());
        dto.setUpdatedAt(lead.getUpdatedAt());
        return dto;
    }
    
    private Lead convertToEntity(LeadDTO dto) {
        Lead lead = new Lead();
        updateEntityFromDTO(lead, dto);
        return lead;
    }
    
    private void updateEntityFromDTO(Lead lead, LeadDTO dto) {
        if (dto.getFirstName() != null) lead.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) lead.setLastName(dto.getLastName());
        if (dto.getSalutation() != null) lead.setSalutation(dto.getSalutation());
        if (dto.getTitle() != null) lead.setTitle(dto.getTitle());
        if (dto.getDepartment() != null) lead.setDepartment(dto.getDepartment());
        if (dto.getEmail1() != null) lead.setEmail1(dto.getEmail1());
        if (dto.getEmail2() != null) lead.setEmail2(dto.getEmail2());
        if (dto.getPhoneMobile() != null) lead.setPhoneMobile(dto.getPhoneMobile());
        if (dto.getPhoneWork() != null) lead.setPhoneWork(dto.getPhoneWork());
        if (dto.getPhoneHome() != null) lead.setPhoneHome(dto.getPhoneHome());
        if (dto.getPhoneOther() != null) lead.setPhoneOther(dto.getPhoneOther());
        if (dto.getPhoneFax() != null) lead.setPhoneFax(dto.getPhoneFax());
        if (dto.getPrimaryAddressStreet() != null) lead.setPrimaryAddressStreet(dto.getPrimaryAddressStreet());
        if (dto.getPrimaryAddressCity() != null) lead.setPrimaryAddressCity(dto.getPrimaryAddressCity());
        if (dto.getPrimaryAddressState() != null) lead.setPrimaryAddressState(dto.getPrimaryAddressState());
        if (dto.getPrimaryAddressPostalcode() != null) lead.setPrimaryAddressPostalcode(dto.getPrimaryAddressPostalcode());
        if (dto.getPrimaryAddressCountry() != null) lead.setPrimaryAddressCountry(dto.getPrimaryAddressCountry());
        if (dto.getDescription() != null) lead.setDescription(dto.getDescription());
        if (dto.getLeadSource() != null) lead.setLeadSource(dto.getLeadSource());
        if (dto.getStatus() != null) lead.setStatus(dto.getStatus());
        if (dto.getAccountName() != null) lead.setAccountName(dto.getAccountName());
        if (dto.getAccountDescription() != null) lead.setAccountDescription(dto.getAccountDescription());
        if (dto.getOpportunityName() != null) lead.setOpportunityName(dto.getOpportunityName());
        if (dto.getOpportunityAmount() != null) lead.setOpportunityAmount(dto.getOpportunityAmount());
        if (dto.getAssignedUserId() != null) lead.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    // Product Interest Management Methods
    public List<LeadProductInterestDTO> getLeadProductInterests(UUID leadId) {
        return leadProductInterestRepository.findByLeadId(leadId).stream()
                .map(this::convertProductInterestToDTO)
                .collect(Collectors.toList());
    }
    
    public LeadProductInterestDTO addProductInterestToLead(UUID leadId, LeadProductInterestDTO interestDTO) {
        LeadProductInterest interest = convertProductInterestToEntity(interestDTO);
        interest.setLeadId(leadId);
        interest = leadProductInterestRepository.save(interest);
        return convertProductInterestToDTO(interest);
    }
    
    public Optional<LeadProductInterestDTO> updateLeadProductInterest(UUID leadId, UUID interestId, LeadProductInterestDTO interestDTO) {
        return leadProductInterestRepository.findById(interestId)
                .filter(i -> i.getLeadId().equals(leadId))
                .map(interest -> {
                    updateProductInterestFromDTO(interest, interestDTO);
                    interest = leadProductInterestRepository.save(interest);
                    return convertProductInterestToDTO(interest);
                });
    }
    
    public boolean deleteLeadProductInterest(UUID leadId, UUID interestId) {
        return leadProductInterestRepository.findById(interestId)
                .filter(i -> i.getLeadId().equals(leadId))
                .map(interest -> {
                    leadProductInterestRepository.delete(interest);
                    return true;
                })
                .orElse(false);
    }
    
    private LeadProductInterestDTO convertProductInterestToDTO(LeadProductInterest interest) {
        LeadProductInterestDTO dto = new LeadProductInterestDTO();
        dto.setId(interest.getId().toString());
        dto.setLeadId(interest.getLeadId().toString());
        dto.setProductId(interest.getProductId().toString());
        dto.setInterestLevel(interest.getInterestLevel());
        dto.setBudgetRange(interest.getBudgetRange());
        dto.setPurchaseTimeline(interest.getPurchaseTimeline());
        dto.setNotes(interest.getNotes());
        dto.setCreatedAt(interest.getCreatedAt());
        dto.setUpdatedAt(interest.getUpdatedAt());
        return dto;
    }
    
    private LeadProductInterest convertProductInterestToEntity(LeadProductInterestDTO dto) {
        LeadProductInterest interest = new LeadProductInterest();
        updateProductInterestFromDTO(interest, dto);
        return interest;
    }
    
    private void updateProductInterestFromDTO(LeadProductInterest interest, LeadProductInterestDTO dto) {
        if (dto.getProductId() != null) interest.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getInterestLevel() != null) interest.setInterestLevel(dto.getInterestLevel());
        if (dto.getBudgetRange() != null) interest.setBudgetRange(dto.getBudgetRange());
        if (dto.getPurchaseTimeline() != null) interest.setPurchaseTimeline(dto.getPurchaseTimeline());
        if (dto.getNotes() != null) interest.setNotes(dto.getNotes());
    }
}

