package net.isicod.erp.projetservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.isicod.erp.projetservice.dto.request.CreateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.UpdateCommentaireRequest;
import net.isicod.erp.projetservice.dto.response.CommentaireResponse;
import net.isicod.erp.projetservice.service.CommentaireService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tickets")
public class CommentaireController {

    private final CommentaireService commentaireService;

    @GetMapping("/{ticketId}/commentaires")
    public ResponseEntity<List<CommentaireResponse>> getCommentaires(@PathVariable UUID ticketId) {
        return ResponseEntity.ok(commentaireService.getCommentaires(ticketId));
    }

    @PostMapping("/{ticketId}/commentaires")
    public ResponseEntity<CommentaireResponse> addCommentaire(
            @PathVariable UUID ticketId,
            @RequestBody CreateCommentaireRequest request) {
        CommentaireResponse commentaire = commentaireService.addCommentaire(ticketId, request);
        return new ResponseEntity<>(commentaire, HttpStatus.CREATED);
    }

    @PostMapping("/commentaires")
    public ResponseEntity<CommentaireResponse> addCommentaire(@Valid @RequestBody CreateCommentaireRequest request) {
        CommentaireResponse commentaire = commentaireService.addCommentaire(null, request);
        return new ResponseEntity<>(commentaire, HttpStatus.CREATED);
    }

    @PutMapping("/commentaires/{commentaireId}")
    public ResponseEntity<CommentaireResponse> updateCommentaire(
            @PathVariable UUID commentaireId,
            @Valid @RequestBody UpdateCommentaireRequest request) {
        return ResponseEntity.ok(commentaireService.updateCommentaire(commentaireId, request));
    }

    @DeleteMapping("/commentaires/{commentaireId}")
    public ResponseEntity<String> deleteCommentaire(@PathVariable UUID commentaireId) {
        commentaireService.deleteCommentaire(commentaireId);
        return ResponseEntity.ok("Commentaire supprimé");
    }
}
