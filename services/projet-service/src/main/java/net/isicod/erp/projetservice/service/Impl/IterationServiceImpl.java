package net.isicod.erp.projetservice.service.Impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import net.isicod.erp.projetservice.dto.request.CloseSprintRequest;
import net.isicod.erp.projetservice.dto.response.CloseSprintResponse;
import net.isicod.erp.projetservice.dto.response.IterationResponse;
import net.isicod.erp.projetservice.entity.Iteration;
import net.isicod.erp.projetservice.entity.StatutIteration;
import net.isicod.erp.projetservice.entity.Ticket;
import net.isicod.erp.projetservice.mapper.IterationMapper;
import net.isicod.erp.projetservice.repository.IterationRepository;
import net.isicod.erp.projetservice.repository.StatutIterationRepository;
import net.isicod.erp.projetservice.repository.TicketRepository;
import net.isicod.erp.projetservice.service.IterationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IterationServiceImpl implements IterationService {

    private static final String STATUT_PLANIFIE = "planifie";
    private static final String STATUT_ACTIF = "actif";
    private static final String STATUT_CLOTURE = "cloture";
    private static final String SPRINT_ACTIF_EXISTE_MESSAGE =
            "Impossible de démarrer. Un seul Sprint actif à la fois est autorisé.";

    private final IterationRepository iterationRepository;
    private final StatutIterationRepository statutIterationRepository;
    private final TicketRepository ticketRepository;
    private final IterationMapper iterationMapper;

    @Override
    @Transactional
    public IterationResponse startSprint(UUID iterationId) {
        Iteration iteration = iterationRepository.findByIdAndDeletedFalse(iterationId)
                .orElseThrow(() -> new EntityNotFoundException("Sprint introuvable"));

        UUID projetId = iteration.getProjet().getId();
        if (iterationRepository.existsByProjet_IdAndStatut_CodeIgnoreCaseAndDeletedFalse(projetId, STATUT_ACTIF)) {
            throw new IllegalStateException(SPRINT_ACTIF_EXISTE_MESSAGE);
        }

        if (!STATUT_PLANIFIE.equalsIgnoreCase(iteration.getStatut().getCode())) {
            throw new IllegalStateException("Seul un Sprint planifié peut être démarré.");
        }

        StatutIteration statutActif = statutIterationRepository.findByCodeIgnoreCase(STATUT_ACTIF)
                .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF introuvable"));

        iteration.setStatut(statutActif);

        return iterationMapper.toResponse(iterationRepository.saveAndFlush(iteration));
    }

    @Override
    @Transactional
    public CloseSprintResponse closeSprint(UUID iterationId, CloseSprintRequest request) {
        Iteration iteration = iterationRepository.findByIdAndDeletedFalse(iterationId)
                .orElseThrow(() -> new EntityNotFoundException("Sprint introuvable"));

        if (!STATUT_ACTIF.equalsIgnoreCase(iteration.getStatut().getCode())) {
            throw new IllegalStateException("Seul un Sprint actif peut être clôturé.");
        }

        List<Ticket> reliquatTickets = ticketRepository
                .findAllByIteration_IdAndDeletedFalseAndStatut_CodeIgnoreCaseNot(iterationId, STATUT_CLOTURE);
        boolean reliquatDetected = !reliquatTickets.isEmpty();
        CloseSprintRequest.ReliquatDestination destination = null;

        if (reliquatDetected) {
            if (request == null || request.getDestination() == null) {
                throw new IllegalArgumentException("La destination du reliquat est obligatoire.");
            }
            destination = request.getDestination();
            transferReliquatTickets(iteration, reliquatTickets, request);
        }

        StatutIteration statutCloture = statutIterationRepository.findByCodeIgnoreCase(STATUT_CLOTURE)
                .orElseThrow(() -> new EntityNotFoundException("Statut CLÔTURÉ introuvable"));

        iteration.setStatut(statutCloture);
        Iteration savedIteration = iterationRepository.saveAndFlush(iteration);

        return CloseSprintResponse.builder()
                .sprint(iterationMapper.toResponse(savedIteration))
                .reliquatDetected(reliquatDetected)
                .transferredTicketsCount(reliquatTickets.size())
                .destination(destination)
                .build();
    }

    private void transferReliquatTickets(Iteration sourceIteration, List<Ticket> tickets, CloseSprintRequest request) {
        if (request.getDestination() == CloseSprintRequest.ReliquatDestination.BACKLOG) {
            tickets.forEach(ticket -> ticket.setIteration(null));
            ticketRepository.saveAll(tickets);
            return;
        }

        if (request.getDestination() == CloseSprintRequest.ReliquatDestination.SPRINT_PLANIFIE) {
            if (request.getTargetIterationId() == null) {
                throw new IllegalArgumentException("Le Sprint planifié cible est obligatoire.");
            }
            Iteration targetIteration = iterationRepository.findByIdAndDeletedFalse(request.getTargetIterationId())
                    .orElseThrow(() -> new EntityNotFoundException("Sprint planifié cible introuvable"));
            if (!sourceIteration.getProjet().getId().equals(targetIteration.getProjet().getId())) {
                throw new IllegalStateException("Le Sprint cible doit appartenir au même projet.");
            }
            if (!STATUT_PLANIFIE.equalsIgnoreCase(targetIteration.getStatut().getCode())) {
                throw new IllegalStateException("Le Sprint cible doit être planifié.");
            }
            tickets.forEach(ticket -> ticket.setIteration(targetIteration));
            ticketRepository.saveAll(tickets);
            return;
        }

        throw new IllegalArgumentException("Destination du reliquat invalide.");
    }
}
