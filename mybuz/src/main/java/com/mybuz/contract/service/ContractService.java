package com.mybuz.contract.service;

import com.mybuz.contract.dto.ContractDTO;
import com.mybuz.contract.dto.ContractRenewalRequest;
import com.mybuz.contract.model.Contract;
import com.mybuz.contract.repository.ContractRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ContractService {
    
    @Autowired
    private ContractRepository contractRepository;
    
    public List<ContractDTO> findAll() {
        return contractRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ContractDTO> findById(UUID id) {
        return contractRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public Optional<ContractDTO> findByContractNumber(String contractNumber) {
        return contractRepository.findByContractNumberAndDeletedAtIsNull(contractNumber)
                .map(this::convertToDTO);
    }
    
    public List<ContractDTO> findByAccountId(UUID accountId) {
        return contractRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContractDTO> findByStatus(String status) {
        return contractRepository.findByStatusAndDeletedAtIsNull(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContractDTO> search(String searchTerm) {
        return contractRepository.searchContracts(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContractDTO> findExpiringContracts(Integer days) {
        LocalDate expirationDate = LocalDate.now().plusDays(days);
        return contractRepository.findContractsExpiringBetween(LocalDate.now(), expirationDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContractDTO> findContractsDueForRenewal() {
        return contractRepository.findContractsDueForRenewal(LocalDate.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ContractDTO> getContractVersions(UUID parentContractId) {
        return contractRepository.findContractVersions(parentContractId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ContractDTO create(ContractDTO contractDTO) {
        Contract contract = convertToEntity(contractDTO);
        
        // Generate contract number if not provided
        if (contract.getContractNumber() == null || contract.getContractNumber().isEmpty()) {
            contract.setContractNumber(generateContractNumber());
        }
        
        // Set renewal date if auto-renew is enabled
        if (contract.getAutoRenew() != null && contract.getAutoRenew() && 
            contract.getRenewalPeriodMonths() != null && contract.getEndDate() != null) {
            contract.setRenewalDate(contract.getEndDate().minusDays(30)); // 30 days before expiration
        }
        
        contract = contractRepository.save(contract);
        return convertToDTO(contract);
    }
    
    public Optional<ContractDTO> update(UUID id, ContractDTO contractDTO) {
        return contractRepository.findByIdAndDeletedAtIsNull(id).map(contract -> {
            updateEntityFromDTO(contract, contractDTO);
            
            // Update renewal date if auto-renew settings changed
            if (contract.getAutoRenew() != null && contract.getAutoRenew() && 
                contract.getRenewalPeriodMonths() != null && contract.getEndDate() != null) {
                contract.setRenewalDate(contract.getEndDate().minusDays(30));
            }
            
            contract = contractRepository.save(contract);
            return convertToDTO(contract);
        });
    }
    
    public ContractDTO renewContract(UUID id, ContractRenewalRequest renewalRequest) {
        Contract originalContract = contractRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Contract not found"));
        
        // Create new contract version
        Contract renewedContract = new Contract();
        renewedContract.setName(originalContract.getName());
        renewedContract.setDescription(originalContract.getDescription());
        renewedContract.setContractType(originalContract.getContractType());
        renewedContract.setAccountId(originalContract.getAccountId());
        renewedContract.setContactId(originalContract.getContactId());
        renewedContract.setOpportunityId(originalContract.getOpportunityId());
        renewedContract.setQuoteId(originalContract.getQuoteId());
        renewedContract.setStartDate(renewalRequest.getNewStartDate());
        renewedContract.setEndDate(renewalRequest.getNewEndDate());
        renewedContract.setRenewalPeriodMonths(renewalRequest.getRenewalPeriodMonths() != null ? 
                                               renewalRequest.getRenewalPeriodMonths() : 
                                               originalContract.getRenewalPeriodMonths());
        renewedContract.setAutoRenew(renewalRequest.getAutoRenew() != null ? 
                                     renewalRequest.getAutoRenew() : 
                                     originalContract.getAutoRenew());
        renewedContract.setTotalContractValue(originalContract.getTotalContractValue());
        renewedContract.setCurrency(originalContract.getCurrency());
        renewedContract.setPaymentTerms(originalContract.getPaymentTerms());
        renewedContract.setBillingFrequency(originalContract.getBillingFrequency());
        renewedContract.setTermsAndConditions(originalContract.getTermsAndConditions());
        renewedContract.setTemplateId(originalContract.getTemplateId());
        renewedContract.setAssignedTo(originalContract.getAssignedTo());
        renewedContract.setStatus("Draft");
        
        // Set versioning
        UUID parentId = originalContract.getParentContractId() != null ? 
                       originalContract.getParentContractId() : 
                       originalContract.getId();
        renewedContract.setParentContractId(parentId);
        renewedContract.setVersion(originalContract.getVersion() + 1);
        
        // Generate new contract number
        renewedContract.setContractNumber(generateContractNumber());
        
        // Set renewal date if auto-renew
        if (renewedContract.getAutoRenew() != null && renewedContract.getAutoRenew() && 
            renewedContract.getRenewalPeriodMonths() != null) {
            renewedContract.setRenewalDate(renewedContract.getEndDate().minusDays(30));
        }
        
        renewedContract = contractRepository.save(renewedContract);
        
        // Update original contract status
        originalContract.setStatus("Renewed");
        contractRepository.save(originalContract);
        
        return convertToDTO(renewedContract);
    }
    
    public ContractDTO createNewVersion(UUID id, ContractDTO contractDTO) {
        Contract originalContract = contractRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Contract not found"));
        
        Contract newVersion = convertToEntity(contractDTO);
        
        // Set versioning
        UUID parentId = originalContract.getParentContractId() != null ? 
                       originalContract.getParentContractId() : 
                       originalContract.getId();
        newVersion.setParentContractId(parentId);
        newVersion.setVersion(originalContract.getVersion() + 1);
        newVersion.setContractNumber(generateContractNumber());
        newVersion.setStatus("Draft");
        
        newVersion = contractRepository.save(newVersion);
        return convertToDTO(newVersion);
    }
    
    public boolean delete(UUID id) {
        return contractRepository.findByIdAndDeletedAtIsNull(id).map(contract -> {
            contract.setDeletedAt(LocalDateTime.now());
            contractRepository.save(contract);
            return true;
        }).orElse(false);
    }
    
    @Scheduled(cron = "0 0 9 * * ?") // Run daily at 9 AM
    public void checkExpiringContracts() {
        // Check contracts expiring in next 30 days
        List<Contract> expiringContracts = contractRepository.findContractsNeedingExpirationAlert(30);
        
        for (Contract contract : expiringContracts) {
            // Mark alert as sent (actual email sending would be handled by notification service)
            contract.setExpirationAlertSent(true);
            contractRepository.save(contract);
        }
    }
    
    @Scheduled(cron = "0 0 9 * * ?") // Run daily at 9 AM
    public void checkRenewalContracts() {
        List<Contract> renewalContracts = contractRepository.findContractsDueForRenewal(LocalDate.now());
        
        for (Contract contract : renewalContracts) {
            if (contract.getAutoRenew() != null && contract.getAutoRenew()) {
                // Auto-renew contract
                ContractRenewalRequest renewalRequest = new ContractRenewalRequest();
                renewalRequest.setNewStartDate(contract.getEndDate().plusDays(1));
                renewalRequest.setNewEndDate(contract.getEndDate().plusMonths(
                    contract.getRenewalPeriodMonths() != null ? contract.getRenewalPeriodMonths() : 12));
                renewalRequest.setRenewalPeriodMonths(contract.getRenewalPeriodMonths());
                renewalRequest.setAutoRenew(true);
                
                renewContract(contract.getId(), renewalRequest);
            } else {
                // Mark renewal alert as sent
                contract.setRenewalAlertSent(true);
                contractRepository.save(contract);
            }
        }
    }
    
    @Scheduled(cron = "0 0 0 * * ?") // Run daily at midnight
    public void updateExpiredContracts() {
        List<Contract> expiredContracts = contractRepository.findExpiringContracts(LocalDate.now());
        
        for (Contract contract : expiredContracts) {
            if (!"Expired".equals(contract.getStatus()) && !"Cancelled".equals(contract.getStatus())) {
                contract.setStatus("Expired");
                contractRepository.save(contract);
            }
        }
    }
    
    private String generateContractNumber() {
        String prefix = "CNT-";
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 8);
    }
    
    private ContractDTO convertToDTO(Contract contract) {
        ContractDTO dto = new ContractDTO();
        dto.setId(contract.getId().toString());
        dto.setContractNumber(contract.getContractNumber());
        dto.setName(contract.getName());
        dto.setDescription(contract.getDescription());
        dto.setContractType(contract.getContractType());
        dto.setAccountId(contract.getAccountId() != null ? contract.getAccountId().toString() : null);
        dto.setContactId(contract.getContactId() != null ? contract.getContactId().toString() : null);
        dto.setOpportunityId(contract.getOpportunityId() != null ? contract.getOpportunityId().toString() : null);
        dto.setQuoteId(contract.getQuoteId() != null ? contract.getQuoteId().toString() : null);
        dto.setStartDate(contract.getStartDate());
        dto.setEndDate(contract.getEndDate());
        dto.setRenewalDate(contract.getRenewalDate());
        dto.setAutoRenew(contract.getAutoRenew());
        dto.setRenewalPeriodMonths(contract.getRenewalPeriodMonths());
        dto.setStatus(contract.getStatus());
        dto.setTotalContractValue(contract.getTotalContractValue());
        dto.setCurrency(contract.getCurrency());
        dto.setPaymentTerms(contract.getPaymentTerms());
        dto.setBillingFrequency(contract.getBillingFrequency());
        dto.setTermsAndConditions(contract.getTermsAndConditions());
        dto.setTemplateId(contract.getTemplateId() != null ? contract.getTemplateId().toString() : null);
        dto.setVersion(contract.getVersion());
        dto.setParentContractId(contract.getParentContractId() != null ? contract.getParentContractId().toString() : null);
        dto.setAssignedTo(contract.getAssignedTo() != null ? contract.getAssignedTo().toString() : null);
        dto.setSignedBy(contract.getSignedBy() != null ? contract.getSignedBy().toString() : null);
        dto.setSignedDate(contract.getSignedDate());
        dto.setExpirationAlertSent(contract.getExpirationAlertSent());
        dto.setRenewalAlertSent(contract.getRenewalAlertSent());
        dto.setDaysUntilExpiration(contract.getDaysUntilExpiration());
        dto.setCreatedBy(contract.getCreatedBy() != null ? contract.getCreatedBy().toString() : null);
        dto.setUpdatedBy(contract.getUpdatedBy() != null ? contract.getUpdatedBy().toString() : null);
        dto.setCreatedAt(contract.getCreatedAt());
        dto.setUpdatedAt(contract.getUpdatedAt());
        return dto;
    }
    
    private Contract convertToEntity(ContractDTO dto) {
        Contract contract = new Contract();
        if (dto.getId() != null) {
            contract.setId(UUID.fromString(dto.getId()));
        }
        contract.setContractNumber(dto.getContractNumber());
        contract.setName(dto.getName());
        contract.setDescription(dto.getDescription());
        contract.setContractType(dto.getContractType());
        if (dto.getAccountId() != null) {
            contract.setAccountId(UUID.fromString(dto.getAccountId()));
        }
        if (dto.getContactId() != null) {
            contract.setContactId(UUID.fromString(dto.getContactId()));
        }
        if (dto.getOpportunityId() != null) {
            contract.setOpportunityId(UUID.fromString(dto.getOpportunityId()));
        }
        if (dto.getQuoteId() != null) {
            contract.setQuoteId(UUID.fromString(dto.getQuoteId()));
        }
        contract.setStartDate(dto.getStartDate());
        contract.setEndDate(dto.getEndDate());
        contract.setRenewalDate(dto.getRenewalDate());
        contract.setAutoRenew(dto.getAutoRenew());
        contract.setRenewalPeriodMonths(dto.getRenewalPeriodMonths());
        contract.setStatus(dto.getStatus());
        contract.setTotalContractValue(dto.getTotalContractValue());
        contract.setCurrency(dto.getCurrency());
        contract.setPaymentTerms(dto.getPaymentTerms());
        contract.setBillingFrequency(dto.getBillingFrequency());
        contract.setTermsAndConditions(dto.getTermsAndConditions());
        if (dto.getTemplateId() != null) {
            contract.setTemplateId(UUID.fromString(dto.getTemplateId()));
        }
        contract.setVersion(dto.getVersion());
        if (dto.getParentContractId() != null) {
            contract.setParentContractId(UUID.fromString(dto.getParentContractId()));
        }
        if (dto.getAssignedTo() != null) {
            contract.setAssignedTo(UUID.fromString(dto.getAssignedTo()));
        }
        if (dto.getSignedBy() != null) {
            contract.setSignedBy(UUID.fromString(dto.getSignedBy()));
        }
        contract.setSignedDate(dto.getSignedDate());
        if (dto.getCreatedBy() != null) {
            contract.setCreatedBy(UUID.fromString(dto.getCreatedBy()));
        }
        if (dto.getUpdatedBy() != null) {
            contract.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
        }
        return contract;
    }
    
    private void updateEntityFromDTO(Contract contract, ContractDTO dto) {
        if (dto.getContractNumber() != null) contract.setContractNumber(dto.getContractNumber());
        if (dto.getName() != null) contract.setName(dto.getName());
        if (dto.getDescription() != null) contract.setDescription(dto.getDescription());
        if (dto.getContractType() != null) contract.setContractType(dto.getContractType());
        if (dto.getAccountId() != null) contract.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null) contract.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getOpportunityId() != null) contract.setOpportunityId(UUID.fromString(dto.getOpportunityId()));
        if (dto.getQuoteId() != null) contract.setQuoteId(UUID.fromString(dto.getQuoteId()));
        if (dto.getStartDate() != null) contract.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) contract.setEndDate(dto.getEndDate());
        if (dto.getRenewalDate() != null) contract.setRenewalDate(dto.getRenewalDate());
        if (dto.getAutoRenew() != null) contract.setAutoRenew(dto.getAutoRenew());
        if (dto.getRenewalPeriodMonths() != null) contract.setRenewalPeriodMonths(dto.getRenewalPeriodMonths());
        if (dto.getStatus() != null) contract.setStatus(dto.getStatus());
        if (dto.getTotalContractValue() != null) contract.setTotalContractValue(dto.getTotalContractValue());
        if (dto.getCurrency() != null) contract.setCurrency(dto.getCurrency());
        if (dto.getPaymentTerms() != null) contract.setPaymentTerms(dto.getPaymentTerms());
        if (dto.getBillingFrequency() != null) contract.setBillingFrequency(dto.getBillingFrequency());
        if (dto.getTermsAndConditions() != null) contract.setTermsAndConditions(dto.getTermsAndConditions());
        if (dto.getTemplateId() != null) contract.setTemplateId(UUID.fromString(dto.getTemplateId()));
        if (dto.getAssignedTo() != null) contract.setAssignedTo(UUID.fromString(dto.getAssignedTo()));
        if (dto.getSignedBy() != null) contract.setSignedBy(UUID.fromString(dto.getSignedBy()));
        if (dto.getSignedDate() != null) contract.setSignedDate(dto.getSignedDate());
        if (dto.getUpdatedBy() != null) contract.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
    }
}

