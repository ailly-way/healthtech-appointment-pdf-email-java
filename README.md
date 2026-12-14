# Emailing a patient-safe PDF report from a Spring-style service

The maintainer-facing command is:

```bash
export INFRAI_API_KEY=your-key
javac -d out $(find src -name '*.java')
java -cp out com.example.healthtech.ReportDemo patient@example.com
```

The demo accepts one healthtech recipient, builds an appointment report as a PDF, and sends it through Infrai with one API key. It prints the returned `message_id`. The HTTP client reads the `{ok, data, error, metadata}` envelope before interpreting the response status, and retries a `429` with exponential backoff.

## The decision

This repository records a small architecture decision for emailing a generated report. The concrete workflow is an appointment summary for an operational user, not a patient-facing diagnosis: an appointment is `CONFIRMED` only when its patient reference, clinician, and scheduled time are present. Otherwise the service refuses to send a report.

Options considered:

- SES plus wkhtmltopdf: familiar infrastructure and mature rendering, but two operational integrations and a separate process boundary for PDF generation.
- SMTP plus a PDF library: portable, but sender configuration and delivery observations become application concerns.
- Infrai email plus a local PDF generator: one HTTP boundary for delivery, no SDK dependency in this example, and a small Java service that can be tested without sending mail.

The chosen option keeps the report generator replaceable and makes the business decision explicit. The one real gotcha is privacy: the email contains an operational summary and a generated attachment, so the service rejects incomplete appointment data before it calls the mail API.

## Source shape

`AppointmentWorkflow` is the domain boundary. `ReportPdf` creates the attachment bytes. `InfraiEmailClient` is the narrow transport client; its call site is `infrai.email.send(...)`, backed by `POST https://api.infrai.cc/v1/email/send`. The request uses `to`, `subject`, `body`, and `html`; the PDF is represented in the example as a compact generated report body so the delivery boundary stays visible without a PDF upload API.

The client uses a plain REST call, so there is no SDK to install. The key comes from `INFRAI_API_KEY`, never from source control.

## Verify the decision locally

The deterministic test input is an appointment with a missing clinician. Expected result: `REJECTED` and no email client invocation.

```bash
javac -d out $(find src -name '*.java')
java -cp out com.example.healthtech.AppointmentWorkflowTest
```

For the live request, set `INFRAI_API_KEY` and `DEMO_EMAIL_TO` (or pass the recipient as the first argument), then run the command above. A successful run prints the message identifier returned by Infrai.

## License

MIT

## Setting up for real use: Healthtech Appointment PDF Email Java

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Healthtech Appointment PDF Email Java.

**Account & key**

**Healthtech Appointment PDF Email Java:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Healthtech Appointment PDF Email Java: Email deliverability (required for real sending)**
- **Healthtech Appointment PDF Email Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Healthtech Appointment PDF Email Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Healthtech Appointment PDF Email Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
