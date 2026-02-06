package com.mybuz.contact.service;

import com.mybuz.contact.dto.ContactDTO;
import com.mybuz.contact.model.Contact;
import com.mybuz.contact.repository.ContactRepository;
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
public class ContactService {
    
    @Autowired
    private ContactRepository contactRepository;
    
    public List<ContactDTO> findAll() {
        return contactRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ContactDTO> findById(UUID id) {
        return contactRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<ContactDTO> search(String searchTerm) {
        return contactRepository.searchContacts(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContactDTO> findByAccountId(UUID accountId) {
        return contactRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContactDTO> findByLeadSource(String leadSource) {
        return contactRepository.findByLeadSource(leadSource).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ContactDTO create(ContactDTO contactDTO) {
        Contact contact = convertToEntity(contactDTO);
        contact = contactRepository.save(contact);
        return convertToDTO(contact);
    }
    
    public Optional<ContactDTO> update(UUID id, ContactDTO contactDTO) {
        return contactRepository.findByIdAndDeletedAtIsNull(id).map(contact -> {
            updateEntityFromDTO(contact, contactDTO);
            contact = contactRepository.save(contact);
            return convertToDTO(contact);
        });
    }
    
    public boolean delete(UUID id) {
        return contactRepository.findByIdAndDeletedAtIsNull(id).map(contact -> {
            contact.setDeletedAt(LocalDateTime.now());
            contactRepository.save(contact);
            return true;
        }).orElse(false);
    }
    
    private ContactDTO convertToDTO(Contact contact) {
        ContactDTO dto = new ContactDTO();
        dto.setId(contact.getId().toString());
        dto.setFirstName(contact.getFirstName());
        dto.setLastName(contact.getLastName());
        dto.setFullName(contact.getFullName());
        dto.setSalutation(contact.getSalutation());
        dto.setTitle(contact.getTitle());
        dto.setDepartment(contact.getDepartment());
        dto.setAccountId(contact.getAccountId() != null ? contact.getAccountId().toString() : null);
        dto.setEmail1(contact.getEmail1());
        dto.setEmail2(contact.getEmail2());
        dto.setPhoneMobile(contact.getPhoneMobile());
        dto.setPhoneWork(contact.getPhoneWork());
        dto.setPhoneHome(contact.getPhoneHome());
        dto.setPhoneOther(contact.getPhoneOther());
        dto.setPhoneFax(contact.getPhoneFax());
        dto.setPrimaryAddressStreet(contact.getPrimaryAddressStreet());
        dto.setPrimaryAddressCity(contact.getPrimaryAddressCity());
        dto.setPrimaryAddressState(contact.getPrimaryAddressState());
        dto.setPrimaryAddressPostalcode(contact.getPrimaryAddressPostalcode());
        dto.setPrimaryAddressCountry(contact.getPrimaryAddressCountry());
        dto.setAltAddressStreet(contact.getAltAddressStreet());
        dto.setAltAddressCity(contact.getAltAddressCity());
        dto.setAltAddressState(contact.getAltAddressState());
        dto.setAltAddressPostalcode(contact.getAltAddressPostalcode());
        dto.setAltAddressCountry(contact.getAltAddressCountry());
        dto.setDescription(contact.getDescription());
        dto.setLeadSource(contact.getLeadSource());
        dto.setBirthdate(contact.getBirthdate());
        dto.setAssistant(contact.getAssistant());
        dto.setAssistantPhone(contact.getAssistantPhone());
        dto.setReportsToId(contact.getReportsToId() != null ? contact.getReportsToId().toString() : null);
        dto.setAssignedUserId(contact.getAssignedUserId() != null ? contact.getAssignedUserId().toString() : null);
        dto.setCreatedAt(contact.getCreatedAt());
        dto.setUpdatedAt(contact.getUpdatedAt());
        return dto;
    }
    
    private Contact convertToEntity(ContactDTO dto) {
        Contact contact = new Contact();
        updateEntityFromDTO(contact, dto);
        return contact;
    }
    
    private void updateEntityFromDTO(Contact contact, ContactDTO dto) {
        if (dto.getFirstName() != null) contact.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) contact.setLastName(dto.getLastName());
        if (dto.getSalutation() != null) contact.setSalutation(dto.getSalutation());
        if (dto.getTitle() != null) contact.setTitle(dto.getTitle());
        if (dto.getDepartment() != null) contact.setDepartment(dto.getDepartment());
        if (dto.getAccountId() != null) contact.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getEmail1() != null) contact.setEmail1(dto.getEmail1());
        if (dto.getEmail2() != null) contact.setEmail2(dto.getEmail2());
        if (dto.getPhoneMobile() != null) contact.setPhoneMobile(dto.getPhoneMobile());
        if (dto.getPhoneWork() != null) contact.setPhoneWork(dto.getPhoneWork());
        if (dto.getPhoneHome() != null) contact.setPhoneHome(dto.getPhoneHome());
        if (dto.getPhoneOther() != null) contact.setPhoneOther(dto.getPhoneOther());
        if (dto.getPhoneFax() != null) contact.setPhoneFax(dto.getPhoneFax());
        if (dto.getPrimaryAddressStreet() != null) contact.setPrimaryAddressStreet(dto.getPrimaryAddressStreet());
        if (dto.getPrimaryAddressCity() != null) contact.setPrimaryAddressCity(dto.getPrimaryAddressCity());
        if (dto.getPrimaryAddressState() != null) contact.setPrimaryAddressState(dto.getPrimaryAddressState());
        if (dto.getPrimaryAddressPostalcode() != null) contact.setPrimaryAddressPostalcode(dto.getPrimaryAddressPostalcode());
        if (dto.getPrimaryAddressCountry() != null) contact.setPrimaryAddressCountry(dto.getPrimaryAddressCountry());
        if (dto.getAltAddressStreet() != null) contact.setAltAddressStreet(dto.getAltAddressStreet());
        if (dto.getAltAddressCity() != null) contact.setAltAddressCity(dto.getAltAddressCity());
        if (dto.getAltAddressState() != null) contact.setAltAddressState(dto.getAltAddressState());
        if (dto.getAltAddressPostalcode() != null) contact.setAltAddressPostalcode(dto.getAltAddressPostalcode());
        if (dto.getAltAddressCountry() != null) contact.setAltAddressCountry(dto.getAltAddressCountry());
        if (dto.getDescription() != null) contact.setDescription(dto.getDescription());
        if (dto.getLeadSource() != null) contact.setLeadSource(dto.getLeadSource());
        if (dto.getBirthdate() != null) contact.setBirthdate(dto.getBirthdate());
        if (dto.getAssistant() != null) contact.setAssistant(dto.getAssistant());
        if (dto.getAssistantPhone() != null) contact.setAssistantPhone(dto.getAssistantPhone());
        if (dto.getReportsToId() != null) contact.setReportsToId(UUID.fromString(dto.getReportsToId()));
        if (dto.getAssignedUserId() != null) contact.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
}

