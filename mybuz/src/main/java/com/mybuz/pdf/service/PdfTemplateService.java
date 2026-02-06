package com.mybuz.pdf.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.mybuz.pdf.dto.PdfGenerationRequest;
import com.mybuz.pdf.dto.PdfTemplateDTO;
import com.mybuz.pdf.model.PdfTemplate;
import com.mybuz.pdf.repository.PdfTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class PdfTemplateService {
    
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");
    
    @Autowired
    private PdfTemplateRepository pdfTemplateRepository;
    
    public List<PdfTemplateDTO> getAllTemplates() {
        return pdfTemplateRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PdfTemplateDTO> getTemplatesByModule(String moduleName) {
        return pdfTemplateRepository.findByModuleNameAndIsActiveTrue(moduleName).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<PdfTemplateDTO> getTemplateById(UUID id) {
        return pdfTemplateRepository.findByIdAndIsActiveTrue(id)
                .map(this::convertToDTO);
    }
    
    public Optional<PdfTemplateDTO> getDefaultTemplate(String moduleName) {
        return pdfTemplateRepository.findByModuleNameAndIsDefaultTrueAndIsActiveTrue(moduleName)
                .map(this::convertToDTO);
    }
    
    public PdfTemplateDTO createTemplate(PdfTemplateDTO templateDTO) {
        PdfTemplate template = convertToEntity(templateDTO);
        
        // If this is set as default, unset other defaults for the same module
        if (template.getIsDefault() != null && template.getIsDefault()) {
            pdfTemplateRepository.findByModuleNameAndIsDefaultTrueAndIsActiveTrue(template.getModuleName())
                    .ifPresent(existingDefault -> {
                        existingDefault.setIsDefault(false);
                        pdfTemplateRepository.save(existingDefault);
                    });
        }
        
        template = pdfTemplateRepository.save(template);
        return convertToDTO(template);
    }
    
    public Optional<PdfTemplateDTO> updateTemplate(UUID id, PdfTemplateDTO templateDTO) {
        return pdfTemplateRepository.findById(id).map(template -> {
            updateEntityFromDTO(template, templateDTO);
            
            // If this is set as default, unset other defaults for the same module
            if (template.getIsDefault() != null && template.getIsDefault()) {
                pdfTemplateRepository.findByModuleNameAndIsDefaultTrueAndIsActiveTrue(template.getModuleName())
                        .ifPresent(existingDefault -> {
                            if (!existingDefault.getId().equals(template.getId())) {
                                existingDefault.setIsDefault(false);
                                pdfTemplateRepository.save(existingDefault);
                            }
                        });
            }
            
            PdfTemplate savedTemplate = pdfTemplateRepository.save(template);
            return convertToDTO(savedTemplate);
        });
    }
    
    public boolean deleteTemplate(UUID id) {
        return pdfTemplateRepository.findById(id).map(template -> {
            if (template.getIsSystem()) {
                throw new IllegalStateException("System templates cannot be deleted");
            }
            pdfTemplateRepository.delete(template);
            return true;
        }).orElse(false);
    }
    
    public byte[] generatePdf(PdfGenerationRequest request) {
        final PdfTemplate template;
        
        if (request.getTemplateId() != null) {
            template = pdfTemplateRepository.findById(UUID.fromString(request.getTemplateId()))
                    .orElseThrow(() -> new IllegalArgumentException("Template not found"));
        } else if (request.getModuleName() != null) {
            template = pdfTemplateRepository.findByModuleNameAndIsDefaultTrueAndIsActiveTrue(request.getModuleName())
                    .orElseThrow(() -> new IllegalArgumentException("No default template found for module: " + request.getModuleName()));
        } else {
            throw new IllegalArgumentException("Template ID or Module Name must be provided");
        }
        
        // Replace variables in templates
        String header = replaceVariables(template.getHeaderTemplate(), request.getData());
        String body = replaceVariables(template.getBodyTemplate(), request.getData());
        String footer = replaceVariables(template.getFooterTemplate(), request.getData());
        String css = template.getCssStyles() != null ? template.getCssStyles() : "";
        
        // Build complete HTML
        String html = buildHtmlDocument(header, body, footer, css);
        
        // Generate PDF
        return generatePdfFromHtml(html, template);
    }
    
    private String replaceVariables(String template, Map<String, Object> data) {
        if (template == null || template.isEmpty()) {
            return "";
        }
        
        String result = template;
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        
        while (matcher.find()) {
            String variableName = matcher.group(1).trim();
            String value = getVariableValue(variableName, data);
            result = result.replace("{{" + variableName + "}}", value);
        }
        
        return result;
    }
    
    private String getVariableValue(String variableName, Map<String, Object> data) {
        if (data == null) {
            return "";
        }
        
        // Support nested properties (e.g., "account.name")
        String[] parts = variableName.split("\\.");
        Object value = data;
        
        for (String part : parts) {
            if (value instanceof Map) {
                value = ((Map<String, Object>) value).get(part);
            } else {
                return "";
            }
            if (value == null) {
                return "";
            }
        }
        
        return value != null ? value.toString() : "";
    }
    
    private String buildHtmlDocument(String header, String body, String footer, String css) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<style>");
        html.append(css);
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        if (header != null && !header.isEmpty()) {
            html.append("<div class=\"header\">");
            html.append(header);
            html.append("</div>");
        }
        
        html.append("<div class=\"body\">");
        html.append(body);
        html.append("</div>");
        
        if (footer != null && !footer.isEmpty()) {
            html.append("<div class=\"footer\">");
            html.append(footer);
            html.append("</div>");
        }
        
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }
    
    private byte[] generatePdfFromHtml(String html, PdfTemplate template) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            
            // Set page size and orientation
            Rectangle pageSize = getPageSize(template.getPageSize());
            if ("Landscape".equals(template.getOrientation())) {
                pageSize = pageSize.rotate();
            }
            
            Document document = new Document(pageSize);
            PdfWriter writer = PdfWriter.getInstance(document, outputStream);
            
            document.open();
            
            // Convert HTML to PDF using XMLWorker
            ByteArrayInputStream inputStream = new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8));
            XMLWorkerHelper.getInstance().parseXHtml(writer, document, inputStream, StandardCharsets.UTF_8);
            
            document.close();
            
            return outputStream.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new RuntimeException("Failed to generate PDF: " + e.getMessage(), e);
        }
    }
    
    private Rectangle getPageSize(String pageSizeStr) {
        if (pageSizeStr == null) {
            return PageSize.A4;
        }
        
        switch (pageSizeStr.toUpperCase()) {
            case "A4":
                return PageSize.A4;
            case "LETTER":
                return PageSize.LETTER;
            case "LEGAL":
                return PageSize.LEGAL;
            case "A3":
                return PageSize.A3;
            case "A5":
                return PageSize.A5;
            default:
                return PageSize.A4;
        }
    }
    
    private PdfTemplateDTO convertToDTO(PdfTemplate template) {
        PdfTemplateDTO dto = new PdfTemplateDTO();
        dto.setId(template.getId().toString());
        dto.setName(template.getName());
        dto.setDescription(template.getDescription());
        dto.setModuleName(template.getModuleName());
        dto.setCategory(template.getCategory());
        dto.setHeaderTemplate(template.getHeaderTemplate());
        dto.setBodyTemplate(template.getBodyTemplate());
        dto.setFooterTemplate(template.getFooterTemplate());
        dto.setCssStyles(template.getCssStyles());
        dto.setPageSize(template.getPageSize());
        dto.setOrientation(template.getOrientation());
        dto.setMargins(template.getMargins());
        dto.setVariables(template.getVariables());
        dto.setIsActive(template.getIsActive());
        dto.setIsSystem(template.getIsSystem());
        dto.setIsDefault(template.getIsDefault());
        dto.setCreatedBy(template.getCreatedBy() != null ? template.getCreatedBy().toString() : null);
        dto.setUpdatedBy(template.getUpdatedBy() != null ? template.getUpdatedBy().toString() : null);
        dto.setCreatedAt(template.getCreatedAt());
        dto.setUpdatedAt(template.getUpdatedAt());
        return dto;
    }
    
    private PdfTemplate convertToEntity(PdfTemplateDTO dto) {
        PdfTemplate template = new PdfTemplate();
        if (dto.getId() != null) {
            template.setId(UUID.fromString(dto.getId()));
        }
        template.setName(dto.getName());
        template.setDescription(dto.getDescription());
        template.setModuleName(dto.getModuleName());
        template.setCategory(dto.getCategory());
        template.setHeaderTemplate(dto.getHeaderTemplate());
        template.setBodyTemplate(dto.getBodyTemplate());
        template.setFooterTemplate(dto.getFooterTemplate());
        template.setCssStyles(dto.getCssStyles());
        template.setPageSize(dto.getPageSize());
        template.setOrientation(dto.getOrientation());
        template.setMargins(dto.getMargins());
        template.setVariables(dto.getVariables());
        template.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        template.setIsSystem(dto.getIsSystem() != null ? dto.getIsSystem() : false);
        template.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false);
        if (dto.getCreatedBy() != null) {
            template.setCreatedBy(UUID.fromString(dto.getCreatedBy()));
        }
        if (dto.getUpdatedBy() != null) {
            template.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
        }
        return template;
    }
    
    private void updateEntityFromDTO(PdfTemplate template, PdfTemplateDTO dto) {
        if (dto.getName() != null) template.setName(dto.getName());
        if (dto.getDescription() != null) template.setDescription(dto.getDescription());
        if (dto.getModuleName() != null) template.setModuleName(dto.getModuleName());
        if (dto.getCategory() != null) template.setCategory(dto.getCategory());
        if (dto.getHeaderTemplate() != null) template.setHeaderTemplate(dto.getHeaderTemplate());
        if (dto.getBodyTemplate() != null) template.setBodyTemplate(dto.getBodyTemplate());
        if (dto.getFooterTemplate() != null) template.setFooterTemplate(dto.getFooterTemplate());
        if (dto.getCssStyles() != null) template.setCssStyles(dto.getCssStyles());
        if (dto.getPageSize() != null) template.setPageSize(dto.getPageSize());
        if (dto.getOrientation() != null) template.setOrientation(dto.getOrientation());
        if (dto.getMargins() != null) template.setMargins(dto.getMargins());
        if (dto.getVariables() != null) template.setVariables(dto.getVariables());
        if (dto.getIsActive() != null) template.setIsActive(dto.getIsActive());
        if (dto.getIsSystem() != null) template.setIsSystem(dto.getIsSystem());
        if (dto.getIsDefault() != null) template.setIsDefault(dto.getIsDefault());
        if (dto.getUpdatedBy() != null) template.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
    }
}

