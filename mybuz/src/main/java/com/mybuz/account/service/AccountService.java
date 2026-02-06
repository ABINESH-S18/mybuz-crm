package com.mybuz.account.service;

import com.mybuz.account.dto.AccountDTO;
import com.mybuz.account.model.Account;
import com.mybuz.account.repository.AccountRepository;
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
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    public List<AccountDTO> findAll() {
        return accountRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<AccountDTO> findById(UUID id) {
        return accountRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<AccountDTO> search(String searchTerm) {
        return accountRepository.searchAccounts(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AccountDTO> findByAccountType(String accountType) {
        return accountRepository.findByAccountType(accountType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AccountDTO> findByParentId(UUID parentId) {
        return accountRepository.findByParentIdAndDeletedAtIsNull(parentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public AccountDTO create(AccountDTO accountDTO) {
        Account account = convertToEntity(accountDTO);
        account = accountRepository.save(account);
        return convertToDTO(account);
    }
    
    public Optional<AccountDTO> update(UUID id, AccountDTO accountDTO) {
        return accountRepository.findByIdAndDeletedAtIsNull(id).map(account -> {
            updateEntityFromDTO(account, accountDTO);
            account = accountRepository.save(account);
            return convertToDTO(account);
        });
    }
    
    public boolean delete(UUID id) {
        return accountRepository.findByIdAndDeletedAtIsNull(id).map(account -> {
            account.setDeletedAt(LocalDateTime.now());
            accountRepository.save(account);
            return true;
        }).orElse(false);
    }
    
    private AccountDTO convertToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId().toString());
        dto.setName(account.getName());
        dto.setAccountType(account.getAccountType());
        dto.setParentId(account.getParentId() != null ? account.getParentId().toString() : null);
        dto.setBillingAddressStreet(account.getBillingAddressStreet());
        dto.setBillingAddressCity(account.getBillingAddressCity());
        dto.setBillingAddressState(account.getBillingAddressState());
        dto.setBillingAddressPostalcode(account.getBillingAddressPostalcode());
        dto.setBillingAddressCountry(account.getBillingAddressCountry());
        dto.setShippingAddressStreet(account.getShippingAddressStreet());
        dto.setShippingAddressCity(account.getShippingAddressCity());
        dto.setShippingAddressState(account.getShippingAddressState());
        dto.setShippingAddressPostalcode(account.getShippingAddressPostalcode());
        dto.setShippingAddressCountry(account.getShippingAddressCountry());
        dto.setPhoneOffice(account.getPhoneOffice());
        dto.setPhoneAlternate(account.getPhoneAlternate());
        dto.setWebsite(account.getWebsite());
        dto.setEmail1(account.getEmail1());
        dto.setEmail2(account.getEmail2());
        dto.setDescription(account.getDescription());
        dto.setIndustry(account.getIndustry());
        dto.setAnnualRevenue(account.getAnnualRevenue());
        dto.setEmployees(account.getEmployees());
        dto.setSicCode(account.getSicCode());
        dto.setTickerSymbol(account.getTickerSymbol());
        dto.setOwnership(account.getOwnership());
        dto.setRating(account.getRating());
        dto.setAssignedUserId(account.getAssignedUserId() != null ? account.getAssignedUserId().toString() : null);
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUpdatedAt(account.getUpdatedAt());
        return dto;
    }
    
    private Account convertToEntity(AccountDTO dto) {
        Account account = new Account();
        updateEntityFromDTO(account, dto);
        return account;
    }
    
    private void updateEntityFromDTO(Account account, AccountDTO dto) {
        if (dto.getName() != null) account.setName(dto.getName());
        if (dto.getAccountType() != null) account.setAccountType(dto.getAccountType());
        if (dto.getParentId() != null) account.setParentId(UUID.fromString(dto.getParentId()));
        if (dto.getBillingAddressStreet() != null) account.setBillingAddressStreet(dto.getBillingAddressStreet());
        if (dto.getBillingAddressCity() != null) account.setBillingAddressCity(dto.getBillingAddressCity());
        if (dto.getBillingAddressState() != null) account.setBillingAddressState(dto.getBillingAddressState());
        if (dto.getBillingAddressPostalcode() != null) account.setBillingAddressPostalcode(dto.getBillingAddressPostalcode());
        if (dto.getBillingAddressCountry() != null) account.setBillingAddressCountry(dto.getBillingAddressCountry());
        if (dto.getShippingAddressStreet() != null) account.setShippingAddressStreet(dto.getShippingAddressStreet());
        if (dto.getShippingAddressCity() != null) account.setShippingAddressCity(dto.getShippingAddressCity());
        if (dto.getShippingAddressState() != null) account.setShippingAddressState(dto.getShippingAddressState());
        if (dto.getShippingAddressPostalcode() != null) account.setShippingAddressPostalcode(dto.getShippingAddressPostalcode());
        if (dto.getShippingAddressCountry() != null) account.setShippingAddressCountry(dto.getShippingAddressCountry());
        if (dto.getPhoneOffice() != null) account.setPhoneOffice(dto.getPhoneOffice());
        if (dto.getPhoneAlternate() != null) account.setPhoneAlternate(dto.getPhoneAlternate());
        if (dto.getWebsite() != null) account.setWebsite(dto.getWebsite());
        if (dto.getEmail1() != null) account.setEmail1(dto.getEmail1());
        if (dto.getEmail2() != null) account.setEmail2(dto.getEmail2());
        if (dto.getDescription() != null) account.setDescription(dto.getDescription());
        if (dto.getIndustry() != null) account.setIndustry(dto.getIndustry());
        if (dto.getAnnualRevenue() != null) account.setAnnualRevenue(dto.getAnnualRevenue());
        if (dto.getEmployees() != null) account.setEmployees(dto.getEmployees());
        if (dto.getSicCode() != null) account.setSicCode(dto.getSicCode());
        if (dto.getTickerSymbol() != null) account.setTickerSymbol(dto.getTickerSymbol());
        if (dto.getOwnership() != null) account.setOwnership(dto.getOwnership());
        if (dto.getRating() != null) account.setRating(dto.getRating());
        if (dto.getAssignedUserId() != null) account.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
}

