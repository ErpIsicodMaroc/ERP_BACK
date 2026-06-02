package net.isicod.erp.projetservice.service;


import net.isicod.erp.projetservice.dto.request.UpdateTicketRequest;
import net.isicod.erp.projetservice.dto.response.TicketResponse;

import java.util.List;
import java.util.UUID;

public interface TicketService {


    TicketResponse assignTicketToUser(UUID ticketId , UUID userId);
    List<TicketResponse> getTickets(UUID projetId);
    TicketResponse updateTicket(UUID ticketId , UpdateTicketRequest updateTicketRequest);
    void deleteTicket(UUID ticketId);
}
