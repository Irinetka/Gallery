package com.example.gallery.controller;

import com.example.gallery.exception.AccessDeniedException;
import com.example.gallery.exception.EntityNotFoundException;
import com.example.gallery.models.CustomerUser;
import com.example.gallery.models.Exhibition;
import com.example.gallery.models.Ticket;
import com.example.gallery.models.User;
import com.example.gallery.repository.UserRepository;
import com.example.gallery.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    @GetMapping
    public List<Ticket> getAll(
            @RequestParam(required = false) Long visitorId,
            @RequestParam(required = false) Long exhibitionId,
            @AuthenticationPrincipal UserDetails currentUser) {

        User current = resolveUser(currentUser);

        // Customer видит только свои билеты
        if ("CUSTOMER".equals(current.getRole())) {
            if (exhibitionId != null) {
                return ticketService.search(current.getId(), exhibitionId);
            }
            return ticketService.showVisitorTickets(current.getId());
        }

        return ticketService.search(visitorId, exhibitionId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getById(@PathVariable Long id) {
        return ticketService.getTicket(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ticket not found",
                        "Check the Ticket ID; it may have been deleted"));
    }

    @PostMapping
    public ResponseEntity<Ticket> create(@RequestBody TicketRequest request) {
        User visitor = new CustomerUser();
        visitor.setId(request.visitorId());

        Exhibition exhibition = new Exhibition();
        exhibition.setId(request.exhibitionId());

        Ticket ticket = new Ticket(
                request.id(),
                visitor,
                exhibition,
                request.visitDateTime(),
                request.price()
        );
        return ResponseEntity.ok(ticketService.createTicket(ticket));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ticket> update(@PathVariable Long id,
                                         @RequestBody Ticket ticket,
                                         @AuthenticationPrincipal UserDetails currentUser) {
        checkOwnership(id, resolveUser(currentUser));
        return ResponseEntity.ok(ticketService.update(id, ticket));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails currentUser) {
        checkOwnership(id, resolveUser(currentUser));
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

    // === Приватные методы ===

    private User resolveUser(UserDetails principal) {
        return userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Current user not found",
                        "Authenticate again via /api/auth/login"));
    }

    private void checkOwnership(Long ticketId, User current) {
        // Admin может редактировать/удалять любой билет
        if ("ADMIN".equals(current.getRole())) return;

        Ticket existing = ticketService.getTicket(ticketId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ticket not found",
                        "Check the ticket ID; it may have been deleted"));

        if (!existing.getVisitor().getId().equals(current.getId())) {
            throw new AccessDeniedException(
                    "You can only modify your own tickets",
                    "Use PUT/DELETE only on tickets purchased by your account");
        }
    }
}