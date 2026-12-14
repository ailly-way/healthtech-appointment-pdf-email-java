package com.example.healthtech;

import java.time.OffsetDateTime;

public final class AppointmentWorkflowTest {
    public static void main(String[] args) {
        Appointment incomplete = new Appointment("PAT-2048", "", OffsetDateTime.parse("2026-10-24T09:30:00+08:00"), "CONFIRMED");
        AppointmentDecision result = new AppointmentWorkflow().decide(incomplete);
        if (result.send()) throw new AssertionError("incomplete appointment must not send");
        if (!result.reason().equals("clinician is required")) throw new AssertionError(result.reason());
        System.out.println("AppointmentWorkflowTest passed: incomplete appointment is rejected");
    }
}
