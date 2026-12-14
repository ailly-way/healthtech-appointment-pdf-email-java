package com.example.healthtech;

public record AppointmentDecision(boolean send, String reason) {
    public static AppointmentDecision accepted() { return new AppointmentDecision(true, "appointment is complete"); }
    public static AppointmentDecision rejected(String reason) { return new AppointmentDecision(false, reason); }
}
