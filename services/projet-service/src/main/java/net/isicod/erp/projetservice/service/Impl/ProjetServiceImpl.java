package net.isicod.erp.projetservice.service.Impl;

import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.client.UserFeignClient;
import net.isicod.erp.projetservice.dto.request.CreateProjetRequest;
import net.isicod.erp.projetservice.dto.request.UpdateProjetRequest;
import net.isicod.erp.projetservice.dto.response.ProjetResponse;
import net.isicod.erp.projetservice.dto.response.UserResponse;
import net.isicod.erp.projetservice.entity.*;
import net.isicod.erp.projetservice.mapper.ProjetMapper;
import net.isicod.erp.projetservice.repository.IterationRepository;
import net.isicod.erp.projetservice.repository.ProjetRepository;
import net.isicod.erp.projetservice.repository.StatutProjetRepository;
import net.isicod.erp.projetservice.repository.TicketRepository;
import net.isicod.erp.projetservice.entity.Projet;
import net.isicod.erp.projetservice.entity.StatutProjet;
import net.isicod.erp.projetservice.mapper.ProjetMapper;
import net.isicod.erp.projetservice.repository.*;
import net.isicod.erp.projetservice.service.ProjetService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import net.isicod.erp.projetservice.dto.response.MembreEquipeResponse;
import net.isicod.erp.projetservice.dto.response.ProjetDetailsResponse;
import java.util.List;
import net.isicod.erp.projetservice.exception.GlobalExceptionHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProjetServiceImpl implements ProjetService {

    private final ProjetRepository projetRepository;
    private final ProjetMapper projetMapper;
    private final StatutProjetRepository statutProjetRepository;
    private final TicketRepository ticketRepository;
    private final IterationRepository iterationRepository;
    private final UserFeignClient userFeignClient;
     private final MembreEquipeRepository membreEquipeRepository;
    private final RapportRepository rapportRepository;

    @Override
    public ProjetResponse createProjet(CreateProjetRequest request) {

        if (projetRepository.existsByCleUnique(request.getCleUnique())) {
            throw new IllegalArgumentException("La clé du projet existe déjà : " + request.getCleUnique());
        }

        if (request.getDateFinPrevue().isBefore(request.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin prévue doit être supérieure ou égale à la date de début");
        }

        StatutProjet statut = statutProjetRepository.findById(request.getStatutId())
                .orElseThrow(() -> new IllegalArgumentException("Statut projet introuvable"));

        Projet projet = projetMapper.toEntity(request);
        projet.setStatut(statut);

        Projet savedProjet = projetRepository.save(projet);

        return projetMapper.toResponse(savedProjet);
    }

    @Override
    public ProjetResponse updateProjet(UUID projetId, UpdateProjetRequest updateProjetRequest) {

        Projet existingProjet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Ce projet n'existe pas"));

        StatutProjet statutProjet = statutProjetRepository.findById(updateProjetRequest.getStatutId())
                .orElseThrow(() -> new EntityNotFoundException("Ce statut n'existe pas"));

        if (!existingProjet.getCleUnique().equals(updateProjetRequest.getCleUnique())) {

            if (projetRepository.existsByCleUnique(updateProjetRequest.getCleUnique())) {
                throw new IllegalStateException("La clé unique existe déjà, veuillez en choisir une autre");
            }

            if (ticketRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
                throw new IllegalStateException("Impossible de modifier la clé unique : le projet contient des tickets actifs");
            }
            if (iterationRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
                throw new IllegalStateException("Impossible de modifier la clé unique : le projet contient des sprints actifs");
            }

        }

        if (!existingProjet.getMethodologie().equals(updateProjetRequest.getMethodologie())) {

            if (iterationRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
                throw new IllegalStateException("Impossible de modifier la méthodologie : le projet contient des sprints actifs");
            }
        }

        projetMapper.updateEntity(updateProjetRequest, existingProjet);
        existingProjet.setStatut(statutProjet);

        Projet savedProjet = projetRepository.save(existingProjet);

        return projetMapper.toResponse(savedProjet);
    }



    @Override
    public void supprimerDefinitivementProjet(UUID projetId) {

        Projet projet = projetRepository.findByIdAndDeletedFalse(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable"));

        if (ticketRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
            throw new IllegalStateException("Impossible de supprimer définitivement ce projet : il contient des tickets actifs");
        }

        if (iterationRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
            throw new IllegalStateException("Impossible de supprimer définitivement ce projet : il contient des itérations actives");
        }

        if (membreEquipeRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
            throw new IllegalStateException("Impossible de supprimer définitivement ce projet : il contient des membres d'équipe actifs");
        }
        if (rapportRepository.existsByProjet_IdAndDeletedFalse(projetId)) {
            throw new IllegalStateException("Impossible de supprimer définitivement ce projet : il contient des rapports actifs");
        }

        projetRepository.delete(projet);
        log.info("Projet supprimé définitivement avec succès. ID : {}", projetId);

    }


    @Override
    @Transactional(readOnly = true)
    public ProjetDetailsResponse consulterDetailsProjet(UUID projetId, UUID utilisateurId) {

        Projet projet = projetRepository.findWithDetailsByIdAndDeletedFalse(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable"));

        boolean utilisateurAutorise = membreEquipeRepository
                .existsByUtilisateurIdAndProjet_IdAndDeletedFalse(utilisateurId, projetId);

        if (!utilisateurAutorise) {
            throw new AccessDeniedException("Access denied");
        }

        List<MembreEquipeResponse> membres = projet.getMembresEquipe()
                .stream()
                .filter(membre -> !membre.isDeleted())
                .map(membre -> MembreEquipeResponse.builder()
                        .id(membre.getId())
                        .utilisateurId(membre.getUtilisateurId())
                        .roleProjetId(membre.getRoleProjet().getId())
                        .roleProjetLabel(membre.getRoleProjet().getLabel())
                        .build())
                .toList();

        long nombreMembres = membres.size();

        long nombreTickets = projet.getTickets()
                .stream()
                .filter(ticket -> !ticket.isDeleted())
                .count();

        long nombreIterations = projet.getIterations()
                .stream()
                .filter(iteration -> !iteration.isDeleted())
                .count();

        return ProjetDetailsResponse.builder()
                .id(projet.getId())
                .nom(projet.getNom())
                .cleUnique(projet.getCleUnique())
                .description(projet.getDescription())
                .budgetEstime(projet.getBudgetEstime())
                .budgetReel(projet.getBudgetReel())
                .methodologie(projet.getMethodologie())
                .statutId(projet.getStatut().getId())
                .statutLabel(projet.getStatut().getLabel())
                .dateDebut(projet.getDateDebut())
                .dateFinPrevue(projet.getDateFinPrevue())
                .dateFinReelle(projet.getDateFinReelle())
                .nombreMembres(nombreMembres)
                .nombreTickets(nombreTickets)
                .nombreIterations(nombreIterations)
                .membres(membres)
                .build();
    }

    @Override
    public  List<ProjetResponse> getMyProjects() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String userKeycloakId = jwt.getSubject();

        UserResponse currentUser;
        try{
            currentUser = userFeignClient.getUserByKeycloakId(userKeycloakId);
        }
        catch (FeignException.NotFound e){
            throw new EntityNotFoundException("Utilisateur introuvable");
        }

        List<Projet> userProjets = projetRepository.findByMembresEquipe_UtilisateurIdAndDeletedFalse(currentUser.getId());
        if(userProjets.isEmpty()){
            throw new IllegalStateException("no projects are found");
        }

        List<ProjetResponse> projets = new ArrayList<>();
        for(Projet projet : userProjets){

            ProjetResponse projetResponse= projetMapper.toResponse(projet);

            int ticketsTotal     = projet.getTickets().size();
            int ticketsTermines  = (int) projet.getTickets().stream()
                    .filter(t -> t.getStatut().getCode().equals("termine"))
                    .count();
            int progression  = ticketsTotal > 0 ? (ticketsTermines * 100 / ticketsTotal) : 0;

            String sprintActif = projet.getIterations().stream()
                    .filter(i -> i.getStatut().getCode().equals("actif"))
                    .map(Iteration::getNom)
                    .findFirst()
                    .orElse(null);

            projetResponse.setTicketsTotal(ticketsTotal);
            projetResponse.setTicketsTermines(ticketsTermines);
            projetResponse.setProgression(progression);
            projetResponse.setSprintActif(sprintActif);

            projets.add(projetResponse);
        }

        return projets;

    }
    @Override
    public ProjetResponse cloturerProjet(UUID projetId) {
        log.info("Début de la clôture du projet avec l'ID : {}", projetId);

        // 1. Récupérer le projet actif (utilise la méthode optimisée du Repository)
        Projet projet = projetRepository.findWithStatusByIdAndDeletedFalse(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable ou déjà supprimé. ID : " + projetId));

        // 2. Récupérer le statut ayant le code "CLOTURE" dans la base de données
        StatutProjet statutCloture = statutProjetRepository.findByCode("CLOTURE")
                .orElseThrow(() -> new EntityNotFoundException("Le statut de référence 'CLOTURE' est introuvable."));

        // 3. Mettre à jour l'entité Projet
        projet.setStatut(statutCloture);
        projet.setDateFinReelle(java.time.LocalDate.now()); // Date du jour de la clôture

        // 4. Sauvegarder les modifications en base de données
        Projet projetCloture = projetRepository.save(projet);
        log.info("Le projet '{}' (ID: {}) a été clôturé avec succès.", projetCloture.getNom(), projetId);

        // 5. Retourner la réponse convertie par votre mapper
        return projetMapper.toResponse(projetCloture);
    }


}