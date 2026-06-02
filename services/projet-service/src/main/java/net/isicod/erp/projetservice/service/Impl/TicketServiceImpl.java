package net.isicod.erp.projetservice.service.Impl;

import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.client.UserFeignClient;
import net.isicod.erp.projetservice.dto.request.UpdateTicketRequest;
import net.isicod.erp.projetservice.dto.response.TicketResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.*;
import net.isicod.erp.projetservice.entity.enums.Methodologie;
import net.isicod.erp.projetservice.mapper.TicketMapper;
import net.isicod.erp.projetservice.repository.*;
import net.isicod.erp.projetservice.service.ProjetService;
import net.isicod.erp.projetservice.service.TicketService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class TicketServiceImpl implements TicketService {

    private static final String STATUT_ITERATION_CLOTURE = "cloture";
    private static final String SPRINT_CLOTURE_LECTURE_SEULE_MESSAGE =
            "Un Sprint clôturé est en lecture seule.";

    private final TicketRepository ticketRepository;
    private final MembreEquipeRepository membreEquipeRepository;
    private final TicketMapper ticketMapper;
    private final ProjetRepository projetRepository;
    private final UserFeignClient userFeignClient;
    private final IterationRepository iterationRepository;
    private final PrioriteRepository prioriteRepository;
    private final TypeTicketRepository typeTicketRepository;
    private final LabelRepository labelRepository;

    @Override
    public TicketResponse assignTicketToUser(UUID ticketId, UUID userId) {
        Ticket ticket = ticketRepository.findByIdAndDeletedFalse(ticketId)
                .orElseThrow( () -> new EntityNotFoundException("Ticket introuvable"));
        ensureTicketSprintIsNotClosed(ticket);

        MembreEquipe membreEquipe = membreEquipeRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow( () -> new EntityNotFoundException("Membre introuvable"));

        if(ticket.getMembreEquipe() != null){
            throw new IllegalStateException("Ce ticket est déjà assigné à une autre personne");
        }
        UUID ticketProjet = ticket.getProjet().getId();
        UUID membreProjet = membreEquipe.getProjet().getId();

        if(ticketProjet != membreProjet){
            throw new IllegalStateException("Utilisateur non autorisé pour ce projet");
        }

        ticket.setMembreEquipe(membreEquipe);
        ticketRepository.save(ticket);

        return ticketMapper.toResponse(ticket);
    }

    @Override
    public List<TicketResponse> getTickets(UUID projetId) {

        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable"));
        Methodologie projetMethodologie = projet.getMethodologie();

        List<Ticket> exitingTickets = ticketRepository.findAllByProjet_IdAndDeletedFalse(projetId);
        List<Ticket> ticketList = new ArrayList<>();

        if(exitingTickets.isEmpty()){
            throw new EntityNotFoundException("Ce projet ne contient aucun ticket");
        }
        else{
            if (projetMethodologie == Methodologie.KANBAN) {
                ticketList = ticketRepository.findTicketsKanban(projetId, "cloture");
                log.info("Tickets found: {}", ticketList.size());
                ticketList.forEach(t -> log.info("Ticket: {} - iteration: {}", t.getTitre(), t.getIteration()));
                if (ticketList.isEmpty()) {
                    throw new EntityNotFoundException("Tous les tickets de ce projet sont clôturés");
                }
            } else if (projetMethodologie == Methodologie.SCRUM) {
                ticketList = ticketRepository.findBoardTicketsScrum(projetId, "actif");
                if (ticketList.isEmpty()) {
                    throw new EntityNotFoundException("Aucun ticket trouvé dans le sprint actif");
                }
            }
        }

        List <TicketResponse> ticketResponses = ticketList
                .stream()
                .map(ticketMapper::toResponse)
                .collect(Collectors.toList());


        return ticketResponses;
    }

    @Override
    public TicketResponse updateTicket(UUID ticketId, UpdateTicketRequest updateTicketRequest) {

        Ticket existingTicket = ticketRepository.findByIdAndDeletedFalse(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket introuvable"));
        ensureTicketSprintIsNotClosed(existingTicket);

        UUID ticketProjetId = existingTicket.getProjet().getId();


        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String userKeycloakId = jwt.getSubject();

        UserResponse user;
        try{
            user = userFeignClient.getUserByKeycloakId(userKeycloakId);
        }
        catch (FeignException.NotFound e){
            throw new EntityNotFoundException("Utilisateur introuvable", e);
        }

//        MembreEquipe currentUser = membreEquipeRepository.findByUtilisateurIdAndDeletedFalse(user.getId())
//                .orElseThrow(() -> new EntityNotFoundException("Membre équipe introuvable"));
//
//        if(existingTicket.getMembreEquipe().getId() != currentUser.getId()){
//            throw new IllegalStateException("Vous n'êtes pas autorisé à modifier ce ticket");
//        }

//        Ticket newTicketParent = null;
//        if(updateTicketRequest.getTicketParentId() != null){
//            newTicketParent = ticketRepository.findByIdAndDeletedFalse(updateTicketRequest.getTicketParentId())
//                    .orElseThrow(() -> new EntityNotFoundException("Ticket parent introuvable"));
//        }
//
//        Iteration newIteration = null;
//        if(updateTicketRequest.getIterationId() != null){
//            newIteration = iterationRepository.findByIdAndDeletedFalse(updateTicketRequest.getIterationId())
//                    .orElseThrow(() -> new EntityNotFoundException("Itération introuvable"));
//        }
//
//        MembreEquipe newMembreEquipe = null;
//        if(updateTicketRequest.getIterationId() != null){
//            newMembreEquipe = membreEquipeRepository.findByIdAndDeletedFalse(updateTicketRequest.getMembreEquipeId())
//                    .orElseThrow(() -> new EntityNotFoundException("Membre Equipe introuvable"));
//        }


        Ticket newTicketParent = ticketRepository.findByIdAndDeletedFalse(updateTicketRequest.getTicketParentId())
                .orElse(null);


        Iteration newIteration = null;
        if (updateTicketRequest.getIterationId() != null) {
            newIteration = iterationRepository.findByIdAndDeletedFalse(updateTicketRequest.getIterationId())
                    .orElseThrow(() -> new EntityNotFoundException("Itération introuvable"));
        }

        MembreEquipe newMembreEquipe = membreEquipeRepository.findByIdAndDeletedFalse(updateTicketRequest.getMembreEquipeId())
                    .orElse(null);


        Priorite newPriorite = null;
        if(updateTicketRequest.getPrioriteId() != null){
            newPriorite = prioriteRepository.findById(updateTicketRequest.getPrioriteId())
                    .orElseThrow(() -> new EntityNotFoundException("Priorité introuvable"));
        }
        TypeTicket  newTypeTicket = null;
        if(updateTicketRequest.getPrioriteId() != null){
            newTypeTicket = typeTicketRepository.findById(updateTicketRequest.getTypeTicketId())
                    .orElseThrow(null);
        }

        Set<Label> newLabels = new HashSet<>(labelRepository.findAllById(updateTicketRequest.getLabelIds()));
//        Set<Ticket> newTickets = new HashSet<>(ticketRepository.findAllByIdInAndDeletedFalse(updateTicketRequest.getTi()));

        ticketMapper.updateEntity(updateTicketRequest,existingTicket);
        existingTicket.setTicketParent(newTicketParent);
        existingTicket.setIteration(newIteration);
        existingTicket.setMembreEquipe(newMembreEquipe);
        existingTicket.setPriorite(newPriorite);
        existingTicket.setTypeTicket(newTypeTicket);
        existingTicket.setLabels(newLabels);
//        existingTicket.setSousTickets(newTickets);

        ticketRepository.save(existingTicket);

        return ticketMapper.toResponse(existingTicket);
    }

    @Override
    public void deleteTicket(UUID ticketId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String userKeycloakId = jwt.getSubject();

        UserResponse currentUser = userFeignClient.getUserByKeycloakId(userKeycloakId);

        Ticket ticket = ticketRepository.findByIdAndDeletedFalse(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket introuvable"));
        ensureTicketSprintIsNotClosed(ticket);

//        if(currentUser.getId() != ticket.getMembreEquipe().getUtilisateurId()){
//            throw new IllegalStateException("Vous n'êtes pas autorisé à supprimer ce ticket");
//        }
        ticket.softDelete(userKeycloakId);
        ticketRepository.save(ticket);

    }

    private void ensureTicketSprintIsNotClosed(Ticket ticket) {
        if (ticket.getIteration() != null
                && ticket.getIteration().getStatut() != null
                && STATUT_ITERATION_CLOTURE.equalsIgnoreCase(ticket.getIteration().getStatut().getCode())) {
            throw new IllegalStateException(SPRINT_CLOTURE_LECTURE_SEULE_MESSAGE);
        }
    }
}
