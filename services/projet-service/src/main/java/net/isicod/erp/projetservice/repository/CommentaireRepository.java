package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommentaireRepository extends JpaRepository<Commentaire, UUID> {

    Optional<Commentaire> findByIdAndDeletedFalse(UUID commentaireId);
    List<Commentaire> findAllByTicket_IdAndDeletedFalseOrderByCreatedAtAsc(UUID ticketId);
}
