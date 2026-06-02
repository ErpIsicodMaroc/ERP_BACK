package net.isicod.erp.authuserservice.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.authuserservice.entity.Utilisateur;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdminGlobalRepository extends BaseRepository<Utilisateur> {

//    Optional<Utilisateur> findByIdAndDeletedFalse(UUID userId);
//    Optional<Utilisateur> findByEmailAndDeletedFalse(String email);
//    Optional<Utilisateur> findByKeycloakId(String keycloakId);
//    boolean existsByEmailAndDeletedFalse(String email);
//    List<Utilisateur> findByProfils_IdAndDeletedFalse(UUID profilId);
//    List<Utilisateur> findByProfils_IdAndDepartement_IdAndDeletedFalse(UUID profilId, UUID departementId);
//    List<Utilisateur> findAllByDepartement_IdAndDeletedFalse(UUID departementId);
//    List<Utilisateur> findByDeletedFalse();
//    boolean existsByEmail(String email);
//    List<Utilisateur> findByDeletedTrue();
//    Optional<Utilisateur> getUserByKeycloakIdAndDeletedFalse(String keycloakId);
//

}

