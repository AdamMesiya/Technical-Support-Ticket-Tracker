package com.techsupport.techsupporttracker.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import com.techsupport.techsupporttracker.model.Ticket;

import java.util.ArrayList;

@RestController 
public class TicketController{
    @GetMapping("/tickets") 
    public ArrayList<Ticket> getTickets(){
        ArrayList<Ticket>tickets = new ArrayList<>();
        tickets.add(new Ticket(1,"Printer Issue","Printer is not connecting"));
        tickets.add(new Ticket(2,"Network Issue","Wifi is not connecting"));
        tickets.add(new Ticket(3,"Login Issue","Login not working"));

        return tickets;
    }
}