package com.example.healthtech;

import java.time.OffsetDateTime;

public record Appointment(String patientReference, String clinician, OffsetDateTime scheduledAt, String status) {}
