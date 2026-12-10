package com.techsupport.techsupporttracker.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.techsupport.techsupporttracker.model.Ticket;
import com.techsupport.techsupporttracker.service.TicketService;
import com.techsupport.techsupporttracker.dto.CreateTicketRequest;
import com.techsupport.techsupporttracker.dto.UpdateTicketStatusRequest;

import java.util.ArrayList;

@RestController 
@RequestMapping("/tickets")
public class TicketController{
    private final TicketService ticketService;

    public TicketController(TicketService ticketService){
        this.ticketService = ticketService;
    }
    // Retrieve All the Tickets
    @GetMapping
    public ArrayList<Ticket> getTickets(){
        ArrayList<Ticket> tickets = ticketService.getAllTickets();
        return tickets;
    }
    // Retrieve Tickets with a specific id
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable("id") int id){
        Ticket ticket = ticketService.findTicketById(id);
        if(ticket != null){
            return ResponseEntity.ok(ticket);
        } else{
            return ResponseEntity.notFound().build();
        }
        
    }
    @PostMapping
    public ResponseEntity<Ticket> createTicket(@RequestBody CreateTicketRequest request){
        String title = request.getTitle();
        String description = request.getDescription();

        Ticket ticket = ticketService.createTicket(title, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(ticket);
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<Ticket> updateTicketStatus(@PathVariable("id") int id, @RequestBody UpdateTicketStatusRequest request){
        try{
            String newStatus = request.getStatus();
            Ticket ticket = ticketService.updateTicketStatus(id, newStatus);
            if(ticket != null){
                return ResponseEntity.ok(ticket);
            }else{
                return ResponseEntity.notFound().build();
            }
        }catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable("id") int id){
        boolean ticketCheck = ticketService.deleteTicket(id);
        if(ticketCheck == true){
            return ResponseEntity.noContent().build();
        }else{
            return ResponseEntity.notFound().build();
        }

    }
}