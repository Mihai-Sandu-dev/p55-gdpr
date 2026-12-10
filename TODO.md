# TODO · P55 (lista de task-uri cerută la checkpoint, catalog §5)

Ordinea din Lab 2: A (live) → B (CI) → C (interviu) → D (cerințe).
În fiecare zi lucrată: un /plan + un /build, commit, AI_LOG scris de mine.
Deciziile de mai jos marcate [propus] devin D- doar după PROPOSAL aprobat.

## Săptămâna 1 · checkpoint duminică 13 dec, 23:59
### Mar 8 dec
- [ ] Programat interviul (cel târziu sâmbătă 12)
- [x] Repo + skill Graffino + repo public cu gh + push
- [x] ~~Cont AWS + alertă de buget [propus: AWS Lightsail]~~ · înlocuit de Render + Neon, D-007
- [x] docs/REQUIREMENTS.md din docs/brief.md
- [x] /plan deploy skeleton: login + /health (verifică DB), HTTPS
### Mie 9 dec
- [x] Deploy automat la merge pe main; docs/DEPLOY.md
- [x] .github/workflows/ci.yml: teste pe Postgres real + ledger-lint.py + audit dependențe, verde
- [x] scripts/smoke.sh
- [ ] Întrebările de interviu (agentul propune, fără răspunsuri)
### Joi 10 dec · laborator (se verifică live, CI, interviu)
- [x] Smoke test 5×PASS pe live (rulat de mine, 10.12, după PR #12)
- [x] Keep-alive: gdportal-keepalive, */10, publicat și verificat de mine în Cloudflare, 10.12; workers.dev oprit
- [x] Machete DS-001, DS-002, DS-004, DS-005 confirmate (docs/design/registry.yaml: status approved)
- [ ] Întrebat profesorul unde dau parola de admin
### Vin 11 dec
- [ ] README (scope, stack, variabile), CONTEXT.md
- [ ] Schema DB + migrații (min. 6 tabele cu relații)
### Sâm 12 dec
- [ ] Interviul făcut (cel târziu azi) → INTERVIEW.md + SYSTEMS.md; întrebări: Q-012, Q-013, Q-015, ordinea acces + ștergere, culorile organizației
- [ ] PROPOSAL-uri care citează interviul; neclarități → Q-
- [ ] Construcția login + antet cu tokeni și logo (DS-001/002), tonul „dumneavoastră”
- [ ] Auth: solicitant (link), operator, responsabil, admin; test rol × rută (401/403)
- [ ] Rate limit login, CSRF, cookie Secure/HttpOnly/SameSite, CSP + HSTS
- [x] Tokens în DESIGN.md + lista ecranelor DS-
### Dum 13 dec · CHECKPOINT
- [ ] Primul /plan pentru twist aprobat; primul mock confirmat
- [ ] Lista din Lab 2: REQUIREMENTS.md, live + /health + login, deploy automat, CI verde, interviu, schema, ≥3 D- (una citează interviul), commit-uri pe ≥3 zile, AI_LOG

## Săptămâna 2 · totul gata până pe 20 dec
- [ ] Lun 14 · Formular public de cerere; răspunsuri uniforme (D-015): rate limit în DB, token aleator în link, răspuns uniform, test XSS
- [ ] Mar 15 · Verificarea identității + jurnal de audit
- [ ] Mar 15 · Decizia D-008: unde stau fișierele, R2 sau bytea (Q-008)
- [ ] Mie 16 · Conectori find/export/erase: DB proprie + sistem extern real
- [ ] Joi 17 · Laborator (review pe live) · Ștergere cu excepții de retenție, idempotentă, anonimizare ireversibilă
- [ ] Vin 18 · Pachet JSON + PDF + ZIP, test „nu scurgi date despre alții”, link cu expirare
- [ ] Sâm 19 · Termene 30 zile, alerte 20/25/29 pe server, raport de conformitate, conturi de test
- [ ] Dum 20 · Demo pe live cu clientul: pachet verificat, raport văzut, feedback în INTERVIEW.md
- [ ] După 2–3 zile de keep-alive · Verificat orele de compute pe Neon
- [ ] Opțional · Q-011: Node în WSL

## Vacanța
- [ ] 21–23 dec · Edge cases + E2E în CI
- [ ] 27–28 dec · Review de securitate, audit dependențe, TOTP [propus]
- [ ] 29–30 dec · Design
- [ ] 3–5 ian · README, ARCHITECTURE.md, API + CONTRACTS, ≥8 D-, ≥10 AI_LOG
- [ ] 6 ian · SUBMISSION.md
- [ ] 7 ian · Prompt „Act as the AI evaluator”
- [ ] 8–9 ian · Reparații + video 3–5 min
- [ ] Dum 10 ian, 23:59 · Livrare în Classroom (repo + URL live)

## Idei (nu acum, notate pe 10 dec)
- Pagină publică de informare: cum prelucrează portalul datele solicitanților (art. 13 GDPR).
- Pagina „Contul meu” pentru personal (de exemplu, schimbarea parolei).
