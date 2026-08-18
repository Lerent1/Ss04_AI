package com.example.demo.dto;

import java.time.LocalDate;

public record OrderTicketRecord(
        String patientName,
        String address,
        String phone,
        String hopitalName,
        String specialty,
        LocalDate appointmentDate ,
        LocalDate appointmentTime
) {
}