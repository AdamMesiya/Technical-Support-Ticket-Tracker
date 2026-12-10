package com.techsupport.techsupporttracker.dto;

public class UpdateTicketStatusRequest{
    private String status;

    public String getStatus(){
        return this.status;
    }

    public void setStatus(String status){
        this.status = status;
    }

}