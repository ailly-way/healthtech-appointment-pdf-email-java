package com.example.healthtech;

import java.util.Objects;

public final class AppointmentWorkflow {
    public AppointmentDecision decide(Appointment appointment) {
        if (appointment == null) return AppointmentDecision.rejected("appointment is required");
        if (blank(appointment.patientReference())) return AppointmentDecision.rejected("patient reference is required");
        if (blank(appointment.clinician())) return AppointmentDecision.rejected("clinician is required");
        if (appointment.scheduledAt() == null) return AppointmentDecision.rejected("scheduled time is required");
        if (!Objects.equals("CONFIRMED", appointment.status())) return AppointmentDecision.rejected("appointment is not confirmed");
        return AppointmentDecision.accepted();
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
