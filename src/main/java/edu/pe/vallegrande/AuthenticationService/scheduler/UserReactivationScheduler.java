package edu.pe.vallegrande.AuthenticationService.scheduler;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import edu.pe.vallegrande.AuthenticationService.repository.UserRepository;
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
        
        LocalDateTime now = LocalDateTime.now();
        
        userRepository.findAll()
            .filter(user -> "SUSPENDED".equals(user.getStatus()))
            .filter(user -> user.getSuspensionEnd() != null)
            .filter(user -> user.getSuspensionEnd().isBefore(now))
            .flatMap(user -> {
                log.info("Reactivando usuario suspendido: {} (suspendido hasta: {})", 
                    user.getUsername(), user.getSuspensionEnd());
                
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
        log.info("Iniciando proceso de desbloqueo automático de usuarios");
        
        LocalDateTime now = LocalDateTime.now();
        
        userRepository.findAll()
            .filter(user -> user.getBlockedUntil() != null)
            .filter(user -> user.getBlockedUntil().isBefore(now))
            .flatMap(user -> {
                log.info("Desbloqueando usuario: {} (bloqueado hasta: {})", 
                    user.getUsername(), user.getBlockedUntil());
                
                user.setBlockedUntil(null);
                user.setBlockReason(null);
                user.setBlockStart(null);
                user.setUpdatedAt(now);
                
                return userRepository.save(user);
            })
            .doOnNext(user -> log.info("Usuario desbloqueado: {}", user.getUsername()))
            .doOnError(error -> log.error("Error al desbloquear usuario: {}", error.getMessage()))
            .subscribe();
        
        log.info("Proceso de desbloqueo completado");
    }
}
