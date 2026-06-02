package net.isicod.erp.projetservice.service;

import net.isicod.erp.projetservice.dto.request.CreateCommentaireRequest;
import net.isicod.erp.projetservice.dto.request.UpdateCommentaireRequest;
import net.isicod.erp.projetservice.dto.response.CommentaireResponse;

import java.util.List;
import java.util.UUID;

public interface CommentaireService {

    CommentaireResponse addCommentaire(UUID ticketId, CreateCommentaireRequest request);
    List<CommentaireResponse> getCommentaires(UUID ticketId);
    CommentaireResponse updateCommentaire(UUID commentaireId, UpdateCommentaireRequest request);
    void deleteCommentaire(UUID commentaireId);
}
