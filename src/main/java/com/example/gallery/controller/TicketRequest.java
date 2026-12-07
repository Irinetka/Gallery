package com.example.gallery.controller;

import java.time.LocalDateTime;

public record TicketRequest(
        Long id,
        Long visitorId,
        Long exhibitionId,
        LocalDateTime visitDateTime,
        Double price
) {}