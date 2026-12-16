# REQUIREMENTS · P55

Sursa: `docs/brief.md` (fișa P55). Câte un rând pentru fiecare cerință must (M-),
cerință tehnică (T-), regulă de twist (TW-) și item din Definition of Done (DoD-).

**Status:** `TODO` = nimic făcut; `PARTIAL` = există cod sau test, dar rândul nu e
îndeplinit complet; `OK` = doar cu un nume de test **și** un `file:line`.

Totul pornește ca `TODO` (2026-12-09).

## Cerințe funcționale (must)

| ID | Cerință | Status | Cod (file:line) | Test (numele testului) | Dovadă live (URL sau pas) |
|---|---|---|---|---|---|
| M-01 | Depunere publică de cerere, fără cont: tip (acces, rectificare, ștergere, portabilitate, opoziție), identificatori (email, telefon, nr. client), text liber; confirmare cu număr de cerere | TODO | — | — | — |
| M-02 | Verificarea identității proporțională: confirmare prin email-ul / telefonul din evidențe, întrebări de verificare din date existente, sau document pentru cazuri incerte; pașii și decizia sunt în jurnal | TODO | — | — | — |
| M-03 | Inventar de sisteme: fiecare sistem are conector (DB proprie, export CSV CRM, API aplicație, mailer) care răspunde la „ce date ai despre identificatorul X” și „șterge / anonimizează X”; rezultatele agregate per cerere | TODO | — | — | — |
| M-04 | Acces / portabilitate: pachet generat (JSON structurat + PDF lizibil + ZIP), cu lista sistemelor consultate și a celor care nu au răspuns; livrat prin link sigur cu expirare | TODO | — | — | — |
| M-05 | Ștergere: plan per sistem cu excepții legale (facturi păstrate N ani, contracte în derulare), aplicat după aprobare, cu dovadă trimisă solicitantului (ce s-a șters, anonimizat, păstrat și de ce) | PARTIAL | src/main/java/ro/p55/gdpr/erasure/ErasurePlanner.java:37 | ErasurePlannerTest.keepsInvoicesWithReasonAndDate, conditionalRetentionIsKeptWithReason | — |
| M-06 | Termene: 30 de zile calendaristice de la primire (cu regulă pentru identitate neverificată), prelungire motivată cu notificarea solicitantului, alerte la 20 / 25 / 29 de zile, raport de conformitate | TODO | — | — | — |
| M-07 | Jurnal de audit append-only pentru fiecare pas și export al dosarului cererii | TODO | — | — | — |
| M-08 | Registru al cererilor și statistici (tipuri, durată medie, sisteme problematice) | TODO | — | — | — |
| M-09 | Roluri: solicitant (link), operator, responsabil (aprobare), admin | PARTIAL | src/main/java/ro/p55/gdpr/security/SecurityConfig.java:53 | RoleMatrixTest.eachRoleGetsOnlyItsRoutes | rutele pe rol sunt provizorii (Q-019); conturile OPERATOR / RESPONSIBLE vin în PR B (D-022) |

## Cerințe tehnice specifice

| ID | Cerință | Status | Cod (file:line) | Test (numele testului) | Dovadă live (URL sau pas) |
|---|---|---|---|---|---|
| T-01 | Conectorii implementează o interfață comună (find / export / erase), fiecare cu teste pe fixtures | TODO | — | — | — |
| T-02 | Un conector picat nu blochează cererea, dar apare în raport | TODO | — | — | — |
| T-03 | Ștergerea e idempotentă și verificabilă (a doua rulare raportează „nimic de șters”) | PARTIAL | src/main/java/ro/p55/gdpr/erasure/ErasurePlanner.java:37 | ErasurePlannerTest.secondRunHasNothingToErase | — |
| T-04 | Anonimizarea e ireversibilă și testată (persoana nu mai poate fi găsită) | TODO | — | — | — |
| T-05 | Pachetul de export nu conține date ale altor persoane (test pe date partajate: o comandă cu doi destinatari) | TODO | — | — | — |
| T-06 | Termenele sunt calculate pe server, în zile calendaristice, cu teste la granițe | TODO | — | — | — |

## 🌀 Twist: ștergi fără să ștergi ce trebuie păstrat, și nu scurgi date despre alții

| ID | Cerință | Status | Cod (file:line) | Test (numele testului) | Dovadă live (URL sau pas) |
|---|---|---|---|---|---|
| TW-01 | Ștergerea nu e DELETE: factura rămâne 10 ani (cu datele de facturare), dar contul, newsletterul și istoricul de navigare dispar | PARTIAL | src/main/java/ro/p55/gdpr/erasure/ErasurePlanner.java:74 | ErasurePlannerTest.deletesWhatHasNoRetention, keepsInvoicesWithReasonAndDate, retentionBoundary | — |
| TW-02 | O comandă cu doi destinatari se anonimizează doar pentru unul | PARTIAL | src/main/java/ro/p55/gdpr/erasure/ErasurePlanner.java:86 | ErasurePlannerTest.sharedOrderAnonymizedOnlyForRequester, planNeverTouchesTheOtherPerson | — |
| TW-03 | Backup-urile care încă au datele (ex. de săptămâna trecută): politica e documentată | TODO | — | — | — |
| TW-04 | Pachetul de acces conține tot ce are organizația despre persoană (inclusiv log-uri, note interne despre ea) | TODO | — | — | — |
| TW-05 | Pachetul de acces nu conține nimic despre altcineva | TODO | — | — | — |
| TW-06 | Răspunsurile sunt uniforme până la verificare: verificarea identității nu dezvăluie dacă o persoană e client | TODO | — | — | — |
| TW-07 | Regulile de retenție vin din interviu și sunt modelate ca date | TODO | — | — | — |

## ✅ Definition of Done

| ID | Cerință | Status | Cod (file:line) | Test (numele testului) | Dovadă live (URL sau pas) |
|---|---|---|---|---|---|
| DoD-01 | Minim 2 sisteme reale (DB proprie + unul extern) răspund la o cerere de acces pe live; pachetul generat a fost verificat cu responsabilul | TODO | — | — | — |
| DoD-02 | Ștergerea respectă excepțiile de retenție și e idempotentă (teste) | TODO | — | — | — |
| DoD-03 | Testul „nu scurgi date despre alții” trece pe cazul cu date partajate | TODO | — | — | — |
| DoD-04 | Termenele și alertele au teste la granițe | TODO | — | — | — |
| DoD-05 | O cerere reală sau simulată a parcurs tot fluxul | TODO | — | — | — |
| DoD-06 | Responsabilul a văzut raportul de conformitate; feedback-ul e în INTERVIEW.md | TODO | — | — | — |
