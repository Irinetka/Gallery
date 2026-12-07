package com.example.gallery.controller;

public record ReviewRequest(
        Long id,
        Long visitorId,
        Long exhibitionId,
        String content,
        Integer rating
) {}