package com.mybuz.campaign.service;

import com.mybuz.campaign.dto.CampaignDTO;
import com.mybuz.campaign.dto.CampaignMemberDTO;
import com.mybuz.campaign.dto.CampaignProductDTO;
import com.mybuz.campaign.model.Campaign;
import com.mybuz.campaign.model.CampaignMember;
import com.mybuz.campaign.model.CampaignProduct;
import com.mybuz.campaign.repository.CampaignMemberRepository;
import com.mybuz.campaign.repository.CampaignProductRepository;
import com.mybuz.campaign.repository.CampaignRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CampaignService {
    
    @Autowired
    private CampaignRepository campaignRepository;
    
    @Autowired
    private CampaignMemberRepository memberRepository;
    
    @Autowired
    private CampaignProductRepository campaignProductRepository;
    
    public List<CampaignDTO> findAll() {
        return campaignRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CampaignDTO> findById(UUID id) {
        return campaignRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<CampaignDTO> findByAssignedUserId(UUID userId) {
        return campaignRepository.findByAssignedUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CampaignDTO> search(String searchTerm) {
        return campaignRepository.searchCampaigns(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CampaignDTO> findByStatus(String status) {
        return campaignRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CampaignDTO> findByCampaignType(String type) {
        return campaignRepository.findByCampaignType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public CampaignDTO create(CampaignDTO campaignDTO) {
        Campaign campaign = convertToEntity(campaignDTO);
        campaign = campaignRepository.save(campaign);
        return convertToDTO(campaign);
    }
    
    public Optional<CampaignDTO> update(UUID id, CampaignDTO campaignDTO) {
        return campaignRepository.findByIdAndDeletedAtIsNull(id).map(campaign -> {
            updateEntityFromDTO(campaign, campaignDTO);
            campaign = campaignRepository.save(campaign);
            return convertToDTO(campaign);
        });
    }
    
    public boolean delete(UUID id) {
        return campaignRepository.findByIdAndDeletedAtIsNull(id).map(campaign -> {
            campaign.setDeletedAt(LocalDateTime.now());
            campaignRepository.save(campaign);
            return true;
        }).orElse(false);
    }
    
    public List<CampaignMemberDTO> getCampaignMembers(UUID campaignId) {
        return memberRepository.findByCampaignId(campaignId).stream()
                .map(this::convertMemberToDTO)
                .collect(Collectors.toList());
    }
    
    public CampaignMemberDTO addCampaignMember(UUID campaignId, CampaignMemberDTO memberDTO) {
        Optional<CampaignMember> existing = memberRepository.findByCampaignIdAndRelatedTypeAndRelatedId(
                campaignId, memberDTO.getRelatedType(), UUID.fromString(memberDTO.getRelatedId()));
        
        if (existing.isPresent()) {
            CampaignMember member = existing.get();
            member.setStatus(memberDTO.getStatus());
            member = memberRepository.save(member);
            return convertMemberToDTO(member);
        }
        
        CampaignMember member = new CampaignMember();
        member.setCampaignId(campaignId);
        member.setRelatedType(memberDTO.getRelatedType());
        member.setRelatedId(UUID.fromString(memberDTO.getRelatedId()));
        member.setStatus(memberDTO.getStatus() != null ? memberDTO.getStatus() : "Sent");
        
        member = memberRepository.save(member);
        updateCampaignStats(campaignId);
        
        return convertMemberToDTO(member);
    }
    
    public boolean removeCampaignMember(UUID campaignId, UUID memberId) {
        Optional<CampaignMember> member = memberRepository.findById(memberId);
        if (member.isPresent() && member.get().getCampaignId().equals(campaignId)) {
            memberRepository.delete(member.get());
            updateCampaignStats(campaignId);
            return true;
        }
        return false;
    }
    
    private void updateCampaignStats(UUID campaignId) {
        Optional<Campaign> campaignOpt = campaignRepository.findById(campaignId);
        if (campaignOpt.isPresent()) {
            Campaign campaign = campaignOpt.get();
            List<CampaignMember> members = memberRepository.findByCampaignId(campaignId);
            
            campaign.setNumSent(members.size());
            campaign.setNumResponded((int) members.stream()
                    .filter(m -> "Responded".equals(m.getStatus()))
                    .count());
            
            campaignRepository.save(campaign);
        }
    }
    
    private CampaignDTO convertToDTO(Campaign campaign) {
        CampaignDTO dto = new CampaignDTO();
        dto.setId(campaign.getId().toString());
        dto.setName(campaign.getName());
        dto.setCampaignType(campaign.getCampaignType());
        dto.setStatus(campaign.getStatus());
        dto.setStartDate(campaign.getStartDate());
        dto.setEndDate(campaign.getEndDate());
        dto.setExpectedRevenue(campaign.getExpectedRevenue());
        dto.setBudgetedCost(campaign.getBudgetedCost());
        dto.setActualCost(campaign.getActualCost());
        dto.setExpectedResponse(campaign.getExpectedResponse());
        dto.setNumSent(campaign.getNumSent());
        dto.setNumResponded(campaign.getNumResponded());
        dto.setNumWon(campaign.getNumWon());
        dto.setNumLost(campaign.getNumLost());
        dto.setDescription(campaign.getDescription());
        dto.setObjective(campaign.getObjective());
        dto.setContent(campaign.getContent());
        dto.setCurrencyId(campaign.getCurrencyId() != null ? campaign.getCurrencyId().toString() : null);
        dto.setAssignedUserId(campaign.getAssignedUserId() != null ? campaign.getAssignedUserId().toString() : null);
        
        // Calculate metrics
        if (campaign.getNumSent() != null && campaign.getNumSent() > 0) {
            BigDecimal responseRate = BigDecimal.valueOf(campaign.getNumResponded() != null ? campaign.getNumResponded() : 0)
                    .divide(BigDecimal.valueOf(campaign.getNumSent()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            dto.setResponseRate(responseRate);
        }
        
        int totalOutcomes = (campaign.getNumWon() != null ? campaign.getNumWon() : 0) + 
                           (campaign.getNumLost() != null ? campaign.getNumLost() : 0);
        if (totalOutcomes > 0) {
            BigDecimal winRate = BigDecimal.valueOf(campaign.getNumWon() != null ? campaign.getNumWon() : 0)
                    .divide(BigDecimal.valueOf(totalOutcomes), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            dto.setWinRate(winRate);
        }
        
        if (campaign.getActualCost() != null && campaign.getActualCost().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal revenue = campaign.getExpectedRevenue() != null ? campaign.getExpectedRevenue() : BigDecimal.ZERO;
            BigDecimal roi = revenue.subtract(campaign.getActualCost())
                    .divide(campaign.getActualCost(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            dto.setRoi(roi);
        }
        
        dto.setCreatedAt(campaign.getCreatedAt());
        dto.setUpdatedAt(campaign.getUpdatedAt());
        return dto;
    }
    
    private Campaign convertToEntity(CampaignDTO dto) {
        Campaign campaign = new Campaign();
        updateEntityFromDTO(campaign, dto);
        return campaign;
    }
    
    private void updateEntityFromDTO(Campaign campaign, CampaignDTO dto) {
        if (dto.getName() != null) campaign.setName(dto.getName());
        if (dto.getCampaignType() != null) campaign.setCampaignType(dto.getCampaignType());
        if (dto.getStatus() != null) campaign.setStatus(dto.getStatus());
        if (dto.getStartDate() != null) campaign.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) campaign.setEndDate(dto.getEndDate());
        if (dto.getExpectedRevenue() != null) campaign.setExpectedRevenue(dto.getExpectedRevenue());
        if (dto.getBudgetedCost() != null) campaign.setBudgetedCost(dto.getBudgetedCost());
        if (dto.getActualCost() != null) campaign.setActualCost(dto.getActualCost());
        if (dto.getExpectedResponse() != null) campaign.setExpectedResponse(dto.getExpectedResponse());
        if (dto.getDescription() != null) campaign.setDescription(dto.getDescription());
        if (dto.getObjective() != null) campaign.setObjective(dto.getObjective());
        if (dto.getContent() != null) campaign.setContent(dto.getContent());
        if (dto.getCurrencyId() != null) campaign.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getAssignedUserId() != null) campaign.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    private CampaignMemberDTO convertMemberToDTO(CampaignMember member) {
        CampaignMemberDTO dto = new CampaignMemberDTO();
        dto.setId(member.getId().toString());
        dto.setCampaignId(member.getCampaignId().toString());
        dto.setRelatedType(member.getRelatedType());
        dto.setRelatedId(member.getRelatedId().toString());
        dto.setStatus(member.getStatus());
        dto.setRespondedDate(member.getRespondedDate());
        dto.setCreatedAt(member.getCreatedAt());
        return dto;
    }
    
    // Product Management Methods
    public List<CampaignProductDTO> getCampaignProducts(UUID campaignId) {
        return campaignProductRepository.findByCampaignId(campaignId).stream()
                .map(this::convertProductToDTO)
                .collect(Collectors.toList());
    }
    
    public CampaignProductDTO addProductToCampaign(UUID campaignId, CampaignProductDTO productDTO) {
        // If setting as primary, unset other primary products
        if (productDTO.getIsPrimary() != null && productDTO.getIsPrimary()) {
            CampaignProduct existingPrimary = campaignProductRepository.findPrimaryProductByCampaignId(campaignId);
            if (existingPrimary != null) {
                existingPrimary.setIsPrimary(false);
                campaignProductRepository.save(existingPrimary);
            }
        }
        
        CampaignProduct product = convertProductToEntity(productDTO);
        product.setCampaignId(campaignId);
        product = campaignProductRepository.save(product);
        return convertProductToDTO(product);
    }
    
    public Optional<CampaignProductDTO> updateCampaignProduct(UUID campaignId, UUID productId, CampaignProductDTO productDTO) {
        return campaignProductRepository.findById(productId)
                .filter(p -> p.getCampaignId().equals(campaignId))
                .map(product -> {
                    // If setting as primary, unset other primary products
                    if (productDTO.getIsPrimary() != null && productDTO.getIsPrimary() && !product.getIsPrimary()) {
                        CampaignProduct existingPrimary = campaignProductRepository.findPrimaryProductByCampaignId(campaignId);
                        if (existingPrimary != null && !existingPrimary.getId().equals(productId)) {
                            existingPrimary.setIsPrimary(false);
                            campaignProductRepository.save(existingPrimary);
                        }
                    }
                    
                    updateProductFromDTO(product, productDTO);
                    product = campaignProductRepository.save(product);
                    return convertProductToDTO(product);
                });
    }
    
    public boolean deleteCampaignProduct(UUID campaignId, UUID productId) {
        return campaignProductRepository.findById(productId)
                .filter(p -> p.getCampaignId().equals(campaignId))
                .map(product -> {
                    campaignProductRepository.delete(product);
                    return true;
                })
                .orElse(false);
    }
    
    private CampaignProductDTO convertProductToDTO(CampaignProduct product) {
        CampaignProductDTO dto = new CampaignProductDTO();
        dto.setId(product.getId().toString());
        dto.setCampaignId(product.getCampaignId().toString());
        dto.setProductId(product.getProductId().toString());
        dto.setIsPrimary(product.getIsPrimary());
        dto.setPromotionDiscount(product.getPromotionDiscount());
        dto.setPromotionMessage(product.getPromotionMessage());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }
    
    private CampaignProduct convertProductToEntity(CampaignProductDTO dto) {
        CampaignProduct product = new CampaignProduct();
        updateProductFromDTO(product, dto);
        return product;
    }
    
    private void updateProductFromDTO(CampaignProduct product, CampaignProductDTO dto) {
        if (dto.getProductId() != null) product.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getIsPrimary() != null) product.setIsPrimary(dto.getIsPrimary());
        if (dto.getPromotionDiscount() != null) product.setPromotionDiscount(dto.getPromotionDiscount());
        if (dto.getPromotionMessage() != null) product.setPromotionMessage(dto.getPromotionMessage());
    }
}

