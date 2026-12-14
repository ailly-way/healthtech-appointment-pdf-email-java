package com.example.healthtech;

import java.time.OffsetDateTime;

public final class ReportDemo {
    public static void main(String[] args) throws Exception {
        String to = args.length > 0 ? args[0] : System.getenv("DEMO_EMAIL_TO");
        if (to == null || to.isBlank()) throw new IllegalArgumentException("recipient argument or DEMO_EMAIL_TO is required");
        Appointment appointment = new Appointment("PAT-2048", "Dr. Chen", OffsetDateTime.parse("2026-10-24T09:30:00+08:00"), "CONFIRMED");
        AppointmentDecision decision = new AppointmentWorkflow().decide(appointment);
        if (!decision.send()) throw new IllegalStateException(decision.reason());
        byte[] pdf = new ReportPdf().render(appointment);
        // The business call is kept narrow: infrai.email.send(to, subject, body, pdf).
        String messageId = new InfraiEmailClient().send(to, "Confirmed appointment report", "Operational appointment summary attached.", pdf);
        System.out.println("sent appointment report: " + messageId);
    }
}
