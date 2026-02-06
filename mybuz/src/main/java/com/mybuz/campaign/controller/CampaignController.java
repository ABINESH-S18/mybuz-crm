package com.mybuz.campaign.controller;

import com.mybuz.campaign.dto.CampaignDTO;
import com.mybuz.campaign.dto.CampaignMemberDTO;
import com.mybuz.campaign.dto.CampaignProductDTO;
import com.mybuz.campaign.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/campaigns")
//@CrossOrigin(origins = "*")
public class CampaignController {
    
    @Autowired
    private CampaignService campaignService;
    
    @GetMapping
    public ResponseEntity<List<CampaignDTO>> getAllCampaigns(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(campaignService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(campaignService.findByStatus(status));
        }
        
        if (type != null && !type.isEmpty()) {
            return ResponseEntity.ok(campaignService.findByCampaignType(type));
        }
        
        return ResponseEntity.ok(campaignService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CampaignDTO> getCampaignById(@PathVariable UUID id) {
        return campaignService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CampaignDTO>> getCampaignsByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(campaignService.findByAssignedUserId(userId));
    }
    
    @GetMapping("/{id}/members")
    public ResponseEntity<List<CampaignMemberDTO>> getCampaignMembers(@PathVariable UUID id) {
        return ResponseEntity.ok(campaignService.getCampaignMembers(id));
    }
    
    @PostMapping
    public ResponseEntity<CampaignDTO> createCampaign(@Valid @RequestBody CampaignDTO campaignDTO) {
        CampaignDTO created = campaignService.create(campaignDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PostMapping("/{id}/members")
    public ResponseEntity<CampaignMemberDTO> addCampaignMember(@PathVariable UUID id,
                                                                  @Valid @RequestBody CampaignMemberDTO memberDTO) {
        CampaignMemberDTO created = campaignService.addCampaignMember(id, memberDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CampaignDTO> updateCampaign(@PathVariable UUID id,
                                                        @Valid @RequestBody CampaignDTO campaignDTO) {
        return campaignService.update(id, campaignDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable UUID id) {
        if (campaignService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{campaignId}/members/{memberId}")
    public ResponseEntity<Void> removeCampaignMember(@PathVariable UUID campaignId,
                                                       @PathVariable UUID memberId) {
        if (campaignService.removeCampaignMember(campaignId, memberId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // Product Management Endpoints
    @GetMapping("/{id}/products")
    public ResponseEntity<List<CampaignProductDTO>> getCampaignProducts(@PathVariable UUID id) {
        return ResponseEntity.ok(campaignService.getCampaignProducts(id));
    }
    
    @PostMapping("/{id}/products")
    public ResponseEntity<CampaignProductDTO> addProductToCampaign(
            @PathVariable UUID id,
            @Valid @RequestBody CampaignProductDTO productDTO) {
        CampaignProductDTO created = campaignService.addProductToCampaign(id, productDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}/products/{productId}")
    public ResponseEntity<CampaignProductDTO> updateCampaignProduct(
            @PathVariable UUID id,
            @PathVariable UUID productId,
            @Valid @RequestBody CampaignProductDTO productDTO) {
        return campaignService.updateCampaignProduct(id, productId, productDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}/products/{productId}")
    public ResponseEntity<Void> deleteCampaignProduct(
            @PathVariable UUID id,
            @PathVariable UUID productId) {
        if (campaignService.deleteCampaignProduct(id, productId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

