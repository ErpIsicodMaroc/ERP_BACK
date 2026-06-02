package net.isicod.erp.projetservice.controller;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.isicod.erp.projetservice.dto.request.UpdateTicketRequest;
import net.isicod.erp.projetservice.dto.response.TicketResponse;
import net.isicod.erp.projetservice.entity.MembreEquipe;
import net.isicod.erp.projetservice.entity.Ticket;
import net.isicod.erp.projetservice.mapper.TicketMapper;
import net.isicod.erp.projetservice.repository.MembreEquipeRepository;
import net.isicod.erp.projetservice.repository.TicketRepository;
import net.isicod.erp.projetservice.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/tickets")
public class TicketContoller {


    private final TicketService ticketService;

    @PatchMapping("/{ticketId}/assign/{userId}")
    public ResponseEntity<TicketResponse> assignTicketToUser(@PathVariable UUID ticketId, @PathVariable UUID userId){
        TicketResponse ticket = ticketService.assignTicketToUser(ticketId,userId);
        return new ResponseEntity<>(ticket,HttpStatus.OK);
    }

    @GetMapping("/get/{projetId}")
    public ResponseEntity<List<TicketResponse>> getTickets(@PathVariable UUID projetId){
        List<TicketResponse> tickets = ticketService.getTickets(projetId);
        return new ResponseEntity<>(tickets,HttpStatus.OK);
    }

    @PutMapping("/update/{ticketId}")
    public ResponseEntity<TicketResponse> updateTicket(@PathVariable UUID ticketId , @RequestBody UpdateTicketRequest updateTicketRequest){
        TicketResponse ticket = ticketService.updateTicket(ticketId,updateTicketRequest);
        return new ResponseEntity<>(ticket,HttpStatus.OK);
    }

    @DeleteMapping("/delete/{ticketId}")
    public ResponseEntity<String> deleteTicket(@PathVariable UUID ticketId){
        ticketService.deleteTicket(ticketId);
        return new ResponseEntity<>("Ticket est supprimé", HttpStatus.OK);
    }
}
