package net.isicod.erp.projetservice.repository;


import feign.Param;
import net.isicod.erp.projetservice.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    Boolean existsByProjet_IdAndDeletedFalse(UUID projetId);
    List<Ticket> findAllByMembreEquipe_IdAndDeletedFalse(UUID membreId);
    Optional<Ticket> findByIdAndDeletedFalse(UUID ticketId);
    List<Ticket> findAllByProjet_IdAndDeletedFalse(UUID projetId);
    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.iteration i LEFT JOIN FETCH t.statut WHERE t.projet.id = :projetId AND t.deleted = false AND t.statut.code != :code AND (t.iteration IS NULL OR i.deleted = false)")
    List<Ticket> findTicketsKanban(@Param("projetId") UUID projetId, @Param("code") String code);
    @Query("SELECT t FROM Ticket t WHERE t.projet.id = :projetId AND t.deleted = false AND t.iteration.statut.code = :code AND t.iteration.deleted = false")
    List<Ticket> findBoardTicketsScrum(@Param("projetId") UUID projetId, @Param("code") String code);
    List<Ticket> findAllByIdInAndDeletedFalse(Set<UUID> ticketIds);
    List<Ticket> findAllByIteration_IdAndDeletedFalse(UUID iterationId);
    List<Ticket> findAllByIteration_IdAndDeletedFalseAndStatut_CodeIgnoreCaseNot(UUID iterationId, String statutCode);

}
