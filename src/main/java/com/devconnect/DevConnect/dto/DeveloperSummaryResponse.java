package com.devconnect.DevConnect.dto;

/** Bounded summary of a developer, used inside project responses (no nested entity graph). */
public record DeveloperSummaryResponse(Long developerId, String name, String email) {
}
