# AI_LOG · P55

## 2026-12-09 · Setup, registru și REQUIREMENTS.md
Unealta: Claude Code (/graffino-agentic-code-setup, prompt liber)

1. Azi i-am cerut sa imi configureze proiectul pentru GitHub.
2. Mi-a dat inapoi sugestii despre ce s-a configurat si cum as putea continua.
3. N-a găsit fișele pe disc, PR-ul #2 a ieșit în plus, a scos „day plan” din Q-001
4. Voi incerca sa dau si mai multe detalii.

## 2026-12-09 – 2026-12-10 · Deploy, CI, smoke test, design

| Subiect | Ce s-a întâmplat |
|---|---|
| Deploy și URL (9–10.12) | AWS și Azure nu s-au putut activa → Render + Neon (D-007). Hash-ul de admin pus de mână a dat erori, primul $ s-a pierdut la copiere → ADMIN_PASSWORD (D-009). PR #7 a intrat pe alt branch, nu în main. Blueprint creat înainte de redenumire → URL cu sufix, refăcut ca gdportal. |
| CI și audit (10.12) | osv-scanner a ieșit verde fără să scaneze dependențele tranzitive. Ai ales Trivy, dar fusese compromis în martie 2026 → binar fixat cu checksum, acțiunile fixate pe SHA, prag HIGH/CRITICAL ca în Lab 2 (D-010). Fluxul de merge: agentul face merge doar după ce scrii tu „merge” (D-011). |
| Smoke test (10.12) | Scriptul aștepta 302, live-ul răspunde 303 → scriptul a fost corectat, iar testul pentru /error a devenit mai strict (orice 3xx). 000 pe liveness: probabil pentru că tocmai rula deploy-ul. |
| Design (10.12) | Fontul e găzduit de aplicație (fără CDN, IP-urile vizitatorilor nu pleacă la terți). Logo-ul SVG desenat din Montserrat, fără „365” (asemănare cu Microsoft 365). Formular: un singur tip pe cerere, emailul provizoriu, text obligatoriu doar la rectificare. Tu ai adăugat rate limit și token aleator în link, iar agentul nu se gândise la ele. |
