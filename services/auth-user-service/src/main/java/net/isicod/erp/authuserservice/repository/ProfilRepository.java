package net.isicod.erp.authuserservice.repository;

import ma.erp.commons.repository.BaseRepository;
import net.isicod.erp.authuserservice.entity.Profil;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface ProfilRepository extends BaseRepository<Profil> {

//    List<Profil> findByDepartementIdAndDeletedFalse(UUID departementId);
//
//    boolean existsByDepartementId(UUID departementId);
//
//    boolean existsByProfilNameAndDepartement_IdAndDeletedFalse(String profilName, UUID departementId);
//
//    boolean existsByProfilNameAndIdNot(String profilName, UUID id);
//
//    boolean existsByKeycloakGroupId(String keycloakGroupId);
//
//    Optional<Profil> findByKeycloakGroupId(String keycloakGroupId);
//
//    boolean existsByProfilNameAndDepartement_Id(String profilName, UUID departementId);
//
//    List<Profil> findAllByDepartement_Id(UUID departementId);

}