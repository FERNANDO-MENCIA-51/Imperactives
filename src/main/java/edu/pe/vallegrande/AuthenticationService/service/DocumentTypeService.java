package edu.pe.vallegrande.AuthenticationService.service;

import edu.pe.vallegrande.AuthenticationService.dto.DocumentTypeResponseDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Servicio para la gestión de tipos de documento
 */
public interface DocumentTypeService {
    
    /**
     * Obtener todos los tipos de documento
     */
    Flux<DocumentTypeResponseDto> getAllDocumentTypes();
    
    /**
     * Obtener tipos de documento activos
     */
    Flux<DocumentTypeResponseDto> getActiveDocumentTypes();
    
    /**
     * Obtener tipo de documento por ID
     */
    Mono<DocumentTypeResponseDto> getDocumentTypeById(Integer id);
    
    /**
     * Obtener tipo de documento por código
     */
    Mono<DocumentTypeResponseDto> getDocumentTypeByCode(String code);
}
