package com.mybuz.opportunity.service;

import com.mybuz.opportunity.dto.KanbanBoardDTO;
import com.mybuz.opportunity.dto.KanbanColumnDTO;
import com.mybuz.opportunity.dto.OpportunityDTO;
import com.mybuz.opportunity.dto.OpportunityProductDTO;
import com.mybuz.opportunity.dto.UpdateStageDTO;
import com.mybuz.opportunity.model.Opportunity;
import com.mybuz.opportunity.model.OpportunityProduct;
import com.mybuz.opportunity.repository.OpportunityRepository;
import com.mybuz.opportunity.repository.OpportunityProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class OpportunityService {
    
    @Autowired
    private OpportunityRepository opportunityRepository;
    
    @Autowired
    private OpportunityProductRepository opportunityProductRepository;
    
    public List<OpportunityDTO> findAll() {
        return opportunityRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<OpportunityDTO> findById(UUID id) {
        return opportunityRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<OpportunityDTO> search(String searchTerm) {
        return opportunityRepository.searchOpportunities(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OpportunityDTO> findBySalesStage(String salesStage) {
        return opportunityRepository.findBySalesStage(salesStage).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OpportunityDTO> findBySalesStages(List<String> stages) {
        return opportunityRepository.findBySalesStages(stages).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OpportunityDTO> findByAccountId(UUID accountId) {
        return opportunityRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OpportunityDTO> findByContactId(UUID contactId) {
        return opportunityRepository.findByContactIdAndDeletedAtIsNull(contactId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public OpportunityDTO create(OpportunityDTO opportunityDTO) {
        Opportunity opportunity = convertToEntity(opportunityDTO);
        opportunity = opportunityRepository.save(opportunity);
        return convertToDTO(opportunity);
    }
    
    public Optional<OpportunityDTO> update(UUID id, OpportunityDTO opportunityDTO) {
        return opportunityRepository.findByIdAndDeletedAtIsNull(id).map(opportunity -> {
            updateEntityFromDTO(opportunity, opportunityDTO);
            opportunity = opportunityRepository.save(opportunity);
            return convertToDTO(opportunity);
        });
    }
    
    public boolean delete(UUID id) {
        return opportunityRepository.findByIdAndDeletedAtIsNull(id).map(opportunity -> {
            opportunity.setDeletedAt(LocalDateTime.now());
            opportunityRepository.save(opportunity);
            return true;
        }).orElse(false);
    }
    
    public KanbanBoardDTO getKanbanBoard() {
        // Define standard sales stages with order
        Map<String, Integer> stageOrder = new LinkedHashMap<>();
        stageOrder.put("Prospecting", 1);
        stageOrder.put("Qualification", 2);
        stageOrder.put("Needs Analysis", 3);
        stageOrder.put("Value Proposition", 4);
        stageOrder.put("Id. Decision Makers", 5);
        stageOrder.put("Perception Analysis", 6);
        stageOrder.put("Proposal/Price Quote", 7);
        stageOrder.put("Negotiation/Review", 8);
        stageOrder.put("Closed Won", 9);
        stageOrder.put("Closed Lost", 10);
        
        // Get all opportunities
        List<OpportunityDTO> allOpportunities = findAll();
        
        // Group by stage
        Map<String, List<OpportunityDTO>> opportunitiesByStage = allOpportunities.stream()
                .collect(Collectors.groupingBy(
                    opp -> opp.getSalesStage() != null ? opp.getSalesStage() : "Prospecting"
                ));
        
        // Create columns
        List<KanbanColumnDTO> columns = new ArrayList<>();
        int order = 1;
        int totalOpportunities = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (Map.Entry<String, Integer> stageEntry : stageOrder.entrySet()) {
            String stage = stageEntry.getKey();
            List<OpportunityDTO> stageOpportunities = opportunitiesByStage.getOrDefault(stage, new ArrayList<>());
            
            KanbanColumnDTO column = new KanbanColumnDTO();
            column.setStage(stage);
            column.setLabel(stage);
            column.setOrder(order++);
            column.setOpportunities(stageOpportunities);
            column.setCount(stageOpportunities.size());
            
            // Calculate total amount for this stage
            BigDecimal stageTotal = stageOpportunities.stream()
                    .filter(opp -> opp.getAmount() != null)
                    .map(OpportunityDTO::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            column.setTotalAmount(stageTotal.intValue());
            
            columns.add(column);
            totalOpportunities += stageOpportunities.size();
            totalAmount = totalAmount.add(stageTotal);
        }
        
        // Handle any stages not in the standard list
        for (Map.Entry<String, List<OpportunityDTO>> entry : opportunitiesByStage.entrySet()) {
            String stage = entry.getKey();
            if (!stageOrder.containsKey(stage)) {
                List<OpportunityDTO> stageOpportunities = entry.getValue();
                
                KanbanColumnDTO column = new KanbanColumnDTO();
                column.setStage(stage);
                column.setLabel(stage);
                column.setOrder(order++);
                column.setOpportunities(stageOpportunities);
                column.setCount(stageOpportunities.size());
                
                BigDecimal stageTotal = stageOpportunities.stream()
                        .filter(opp -> opp.getAmount() != null)
                        .map(OpportunityDTO::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                column.setTotalAmount(stageTotal.intValue());
                
                columns.add(column);
                totalOpportunities += stageOpportunities.size();
                totalAmount = totalAmount.add(stageTotal);
            }
        }
        
        KanbanBoardDTO board = new KanbanBoardDTO();
        board.setColumns(columns);
        board.setTotalOpportunities(totalOpportunities);
        board.setTotalAmount(totalAmount.intValue());
        
        return board;
    }
    
    public Optional<OpportunityDTO> updateStage(UUID id, UpdateStageDTO updateStageDTO) {
        return opportunityRepository.findByIdAndDeletedAtIsNull(id).map(opportunity -> {
            if (updateStageDTO.getSalesStage() != null) {
                opportunity.setSalesStage(updateStageDTO.getSalesStage());
            }
            if (updateStageDTO.getProbability() != null) {
                opportunity.setProbability(updateStageDTO.getProbability());
            }
            opportunity = opportunityRepository.save(opportunity);
            return convertToDTO(opportunity);
        });
    }
    
    private OpportunityDTO convertToDTO(Opportunity opportunity) {
        OpportunityDTO dto = new OpportunityDTO();
        dto.setId(opportunity.getId().toString());
        dto.setName(opportunity.getName());
        dto.setAccountId(opportunity.getAccountId() != null ? opportunity.getAccountId().toString() : null);
        dto.setContactId(opportunity.getContactId() != null ? opportunity.getContactId().toString() : null);
        dto.setAmount(opportunity.getAmount());
        dto.setCurrencyId(opportunity.getCurrencyId() != null ? opportunity.getCurrencyId().toString() : null);
        dto.setDateClosed(opportunity.getDateClosed());
        dto.setSalesStage(opportunity.getSalesStage());
        dto.setProbability(opportunity.getProbability());
        dto.setNextStep(opportunity.getNextStep());
        dto.setDescription(opportunity.getDescription());
        dto.setLeadSource(opportunity.getLeadSource());
        dto.setCampaignId(opportunity.getCampaignId() != null ? opportunity.getCampaignId().toString() : null);
        dto.setType(opportunity.getType());
        dto.setAssignedUserId(opportunity.getAssignedUserId() != null ? opportunity.getAssignedUserId().toString() : null);
        dto.setCreatedAt(opportunity.getCreatedAt());
        dto.setUpdatedAt(opportunity.getUpdatedAt());
        return dto;
    }
    
    private Opportunity convertToEntity(OpportunityDTO dto) {
        Opportunity opportunity = new Opportunity();
        updateEntityFromDTO(opportunity, dto);
        return opportunity;
    }
    
    private void updateEntityFromDTO(Opportunity opportunity, OpportunityDTO dto) {
        if (dto.getName() != null) opportunity.setName(dto.getName());
        if (dto.getAccountId() != null) opportunity.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null) opportunity.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getAmount() != null) opportunity.setAmount(dto.getAmount());
        if (dto.getCurrencyId() != null) opportunity.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getDateClosed() != null) opportunity.setDateClosed(dto.getDateClosed());
        if (dto.getSalesStage() != null) opportunity.setSalesStage(dto.getSalesStage());
        if (dto.getProbability() != null) opportunity.setProbability(dto.getProbability());
        if (dto.getNextStep() != null) opportunity.setNextStep(dto.getNextStep());
        if (dto.getDescription() != null) opportunity.setDescription(dto.getDescription());
        if (dto.getLeadSource() != null) opportunity.setLeadSource(dto.getLeadSource());
        if (dto.getCampaignId() != null) opportunity.setCampaignId(UUID.fromString(dto.getCampaignId()));
        if (dto.getType() != null) opportunity.setType(dto.getType());
        if (dto.getAssignedUserId() != null) opportunity.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    // Product Management Methods
    public List<OpportunityProductDTO> getOpportunityProducts(UUID opportunityId) {
        return opportunityProductRepository.findByOpportunityIdOrderBySortOrderAsc(opportunityId).stream()
                .map(this::convertProductToDTO)
                .collect(Collectors.toList());
    }
    
    public OpportunityProductDTO addProductToOpportunity(UUID opportunityId, OpportunityProductDTO productDTO) {
        OpportunityProduct product = convertProductToEntity(productDTO);
        product.setOpportunityId(opportunityId);
        product = opportunityProductRepository.save(product);
        
        // Recalculate opportunity amount
        recalculateOpportunityAmount(opportunityId);
        
        return convertProductToDTO(product);
    }
    
    public Optional<OpportunityProductDTO> updateOpportunityProduct(UUID opportunityId, UUID productId, OpportunityProductDTO productDTO) {
        return opportunityProductRepository.findById(productId)
                .filter(p -> p.getOpportunityId().equals(opportunityId))
                .map(product -> {
                    updateProductFromDTO(product, productDTO);
                    product = opportunityProductRepository.save(product);
                    
                    // Recalculate opportunity amount
                    recalculateOpportunityAmount(opportunityId);
                    
                    return convertProductToDTO(product);
                });
    }
    
    public boolean deleteOpportunityProduct(UUID opportunityId, UUID productId) {
        return opportunityProductRepository.findById(productId)
                .filter(p -> p.getOpportunityId().equals(opportunityId))
                .map(product -> {
                    opportunityProductRepository.delete(product);
                    
                    // Recalculate opportunity amount
                    recalculateOpportunityAmount(opportunityId);
                    
                    return true;
                })
                .orElse(false);
    }
    
    private void recalculateOpportunityAmount(UUID opportunityId) {
        BigDecimal total = opportunityProductRepository.getTotalAmountByOpportunityId(opportunityId);
        final BigDecimal finalTotal = (total != null) ? total : BigDecimal.ZERO;
        
        opportunityRepository.findById(opportunityId).ifPresent(opportunity -> {
            opportunity.setAmount(finalTotal);
            opportunityRepository.save(opportunity);
        });
    }
    
    private OpportunityProductDTO convertProductToDTO(OpportunityProduct product) {
        OpportunityProductDTO dto = new OpportunityProductDTO();
        dto.setId(product.getId().toString());
        dto.setOpportunityId(product.getOpportunityId().toString());
        dto.setProductId(product.getProductId() != null ? product.getProductId().toString() : null);
        dto.setProductName(product.getProductName());
        dto.setProductCode(product.getProductCode());
        dto.setDescription(product.getDescription());
        dto.setQuantity(product.getQuantity());
        dto.setUnitPrice(product.getUnitPrice());
        dto.setDiscountPercent(product.getDiscountPercent());
        dto.setDiscountAmount(product.getDiscountAmount());
        dto.setTaxRate(product.getTaxRate());
        dto.setTaxAmount(product.getTaxAmount());
        dto.setLineTotal(product.getLineTotal());
        dto.setSortOrder(product.getSortOrder());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }
    
    private OpportunityProduct convertProductToEntity(OpportunityProductDTO dto) {
        OpportunityProduct product = new OpportunityProduct();
        updateProductFromDTO(product, dto);
        return product;
    }
    
    private void updateProductFromDTO(OpportunityProduct product, OpportunityProductDTO dto) {
        if (dto.getProductId() != null) product.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getProductName() != null) product.setProductName(dto.getProductName());
        if (dto.getProductCode() != null) product.setProductCode(dto.getProductCode());
        if (dto.getDescription() != null) product.setDescription(dto.getDescription());
        if (dto.getQuantity() != null) product.setQuantity(dto.getQuantity());
        if (dto.getUnitPrice() != null) product.setUnitPrice(dto.getUnitPrice());
        if (dto.getDiscountPercent() != null) product.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getDiscountAmount() != null) product.setDiscountAmount(dto.getDiscountAmount());
        if (dto.getTaxRate() != null) product.setTaxRate(dto.getTaxRate());
        if (dto.getTaxAmount() != null) product.setTaxAmount(dto.getTaxAmount());
        if (dto.getSortOrder() != null) product.setSortOrder(dto.getSortOrder());
    }
}

