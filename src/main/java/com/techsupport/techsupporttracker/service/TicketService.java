package com.techsupport.techsupporttracker.service;

import org.springframework.stereotype.Service;
import com.techsupport.techsupporttracker.model.Ticket;
import java.util.ArrayList;
@Service
public class TicketService{
    private final ArrayList <Ticket> tickets = new ArrayList<>();
    private int nextId = 1;

    public TicketService(){
    }

    private Ticket copyTicket(Ticket ticket){
        int id = ticket.getId();
        String title = ticket.getTitle();
        String description = ticket.getDescription();
        String status = ticket.getStatus();
        ticket = new Ticket(id,title,description,status);

        return ticket;
    }
    private int generateTicketId(){
        return nextId++;
    }

    public synchronized Ticket createTicket(String title, String description){
        int id = generateTicketId();
        Ticket ticket = new Ticket(id,title,description);
        tickets.add(ticket);
        return copyTicket(ticket);
    }

    public synchronized ArrayList<Ticket> getAllTickets(){
        ArrayList <Ticket> copiedTickets = new ArrayList<>();
        for(Ticket currentTicket : tickets){
            copiedTickets.add(copyTicket(currentTicket));
        }
        return copiedTickets;
    }
    
    private Ticket findStoredTicketId(int id){
        for(Ticket currentTicket : tickets){
            if(currentTicket.getId() == id){
                return currentTicket;
            }
        }
        return null;
    }

    public synchronized Ticket findTicketById(int id){
        Ticket ticket = findStoredTicketId(id);
        if(ticket != null){
            return copyTicket(ticket);
        }else{
            return null;
        }
    }
    private boolean isValidStatus(String status){
        if("Open".equalsIgnoreCase(status) || "In Progress".equalsIgnoreCase(status) || "Closed".equalsIgnoreCase(status)){
            return true;
        }else {
            return false;
        }
    }

    private String formatStatus(String status){
        if("Open".equalsIgnoreCase(status)){
            return "Open";
        }else if("In Progress".equalsIgnoreCase(status)){
            return "In Progress";
        }else if("Closed".equalsIgnoreCase(status)){
            return "Closed";
        }else{
            throw new IllegalArgumentException("Invalid ticket status");
        }
    }

    
    public synchronized Ticket updateTicketStatus(int id, String newStatus){
        if(!isValidStatus(newStatus)){
            throw new IllegalArgumentException("Invalid ticket status");
        }
        Ticket ticket = findStoredTicketId(id);
        if(ticket == null){
            return null;
        }
        ticket.setStatus(formatStatus(newStatus));
     
        
        return copyTicket(ticket);
    }

    public synchronized boolean deleteTicket(int id){
        Ticket ticket = findStoredTicketId(id);
        boolean ticketCheck = false;
        if(ticket != null){
            ticketCheck = tickets.remove(ticket);
            return ticketCheck;
        } else {
            return ticketCheck;
        }
    }
}
