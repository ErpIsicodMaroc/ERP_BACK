package net.isicod.erp.projetservice.repository;

import net.isicod.erp.projetservice.entity.TypeTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TypeTicketRepository extends JpaRepository<TypeTicket, UUID> {
}
