package edu.pe.vallegrande.AuthenticationService.scheduler;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import edu.pe.vallegrande.AuthenticationService.repository.UserRepository;
import edu.pe.vallegrande.AuthenticationService.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Scheduler para reactivación automática de usuarios suspendidos y desbloqueados
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserReactivationScheduler {
    
    private final UserRepository userRepository;
    
    /**
     * Se ejecuta cada hora para verificar usuarios que deben reactivarse
     * Cron: 0 0 * * * * = cada hora en punto
     */
    @Scheduled(cron = "0 0 * * * *")
    public void reactivateSuspendedUsers() {
        log.info("Iniciando proceso de reactivación automática de usuarios suspendidos");
        
        LocalDateTime now = DateTimeUtil.nowInPeru();
        
        userRepository.findAll()
            .filter(user -> "SUSPENDED".equals(user.getStatus()))
            .filter(user -> user.getSuspensionEnd() != null)
            .filter(user -> DateTimeUtil.isPast(user.getSuspensionEnd()))
            .flatMap(user -> {
                log.info("Reactivando usuario suspendido: {} (suspendido hasta: {})", 
                    user.getUsername(), DateTimeUtil.formatForDisplay(user.getSuspensionEnd()));
                
                user.setStatus("ACTIVE");
                user.setSuspensionReason(null);
                user.setSuspensionStart(null);
                user.setSuspensionEnd(null);
                user.setSuspendedBy(null);
                user.setUpdatedAt(now);
                
                return userRepository.save(user);
            })
            .doOnNext(user -> log.info("Usuario reactivado: {}", user.getUsername()))
            .doOnError(error -> log.error("Error al reactivar usuario: {}", error.getMessage()))
            .subscribe();
        
        log.info("Proceso de reactivación completado");
    }
    
    /**
     * Se ejecuta cada 15 minutos para desbloquear usuarios
     * Cron: 0 asterisco-barra15 * * * * = cada 15 minutos
     */
    @Scheduled(cron = "0 */15 * * * *")
    public void unblockUsers() {
        log.info("🔄 Iniciando proceso de desbloqueo automático de usuarios");
        
        LocalDateTime now = DateTimeUtil.nowInPeru();
        log.info("⏰ Hora actual (Perú): {}", DateTimeUtil.formatForDisplay(now));
        
        userRepository.findAll()
            .filter(user -> user.getBlockedUntil() != null)
            .doOnNext(user -> log.debug("Verificando usuario: {}, blockedUntil: {}, isPast: {}", 
                user.getUsername(), 
                DateTimeUtil.formatForDisplay(user.getBlockedUntil()),
                DateTimeUtil.isPast(user.getBlockedUntil())))
            .filter(user -> DateTimeUtil.isPast(user.getBlockedUntil()))
            .flatMap(user -> {
                log.info("🔓 Desbloqueando usuario: {} (bloqueado hasta: {}), areaId: {}, positionId: {}", 
                    user.getUsername(), 
                    DateTimeUtil.formatForDisplay(user.getBlockedUntil()),
                    user.getAreaId(),
                    user.getPositionId());
                
                // IMPORTANTE: Solo modificar campos relacionados con el bloqueo
                // NO tocar: areaId, positionId, directManagerId, username, personId, etc.
                user.setBlockedUntil(null);
                user.setBlockReason(null);
                user.setBlockStart(null);
                user.setLoginAttempts(0);
                user.setUpdatedAt(now);
                
                // Guardar el usuario completo (preserva todos los demás campos)
                return userRepository.save(user)
                    .doOnSuccess(savedUser -> log.info("✅ Usuario {} desbloqueado. Área preservada: {}, Cargo preservado: {}", 
                        savedUser.getUsername(), savedUser.getAreaId(), savedUser.getPositionId()));
            })
            .doOnError(error -> log.error("❌ Error al desbloquear usuario: {}", error.getMessage(), error))
            .doOnComplete(() -> log.info("✅ Proceso de desbloqueo completado"))
            .subscribe();
    }
}
