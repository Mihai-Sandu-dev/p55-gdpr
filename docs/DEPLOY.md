# DEPLOY · P55

Hosting: Render (web service gratuit, Docker) + Neon Postgres (D-007).
Fiecare merge pe `main` face deploy automat (D-003). Nimic nu se publică fără acordul tău.

## Cum arată
- `Dockerfile` construiește jar-ul (Java 21) și îl rulează ca utilizator non-root.
  Testele nu rulează în build-ul Docker, pentru că au nevoie de Docker (Testcontainers).
  Rulează local și în CI.
- `render.yaml` (Blueprint) descrie serviciul: `plan: free`, `region: frankfurt`,
  `healthCheckPath: /health`, deploy automat la fiecare commit pe `main` cu CI verde.
- HTTPS-ul îl termină Render. Aplicația citește `X-Forwarded-*`, iar cookie-ul de
  sesiune e `Secure`, `HttpOnly`, `SameSite=Lax`.
- Migrările (Flyway, `src/main/resources/db/migration/`) rulează la pornirea aplicației,
  la fiecare deploy. Planul gratuit Render nu are comandă de pre-deploy.
- Discul Render e efemer: nimic din ce trebuie păstrat nu se scrie pe disc. Unde merg
  documentele și pachetele e încă deschis (D-008 propus, Q-008, decis pe 15 dec).

## Variabilele de mediu pe Render
Le pui doar în dashboard-ul Render (Environment). Nu se scriu în niciun fișier.
Dacă lipsește una, aplicația refuză să pornească și numește variabila în log.

| Nume | Ce conține |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host-neon>/<baza>?sslmode=require` |
| `DB_USERNAME` | userul Neon |
| `DB_PASSWORD` | parola Neon |
| `ADMIN_EMAIL` | emailul primului admin |
| `ADMIN_PASSWORD` | parola primului admin: cel puțin 12 caractere, cel mult 72 de octeți |

`SPRING_PROFILES_ACTIVE=prod` și `JAVA_TOOL_OPTIONS` (memorie pentru 512 MB) sunt deja în
`render.yaml`. `PORT` și `RENDER=true` le pune Render. Pe Render, aplicația refuză să pornească
fără profilul `prod` și scrie în log ce variabilă lipsește.

> `render.yaml` se aplică doar unui serviciu creat ca **Blueprint**, la următorul sync
> (automat la push pe `main`, dacă Auto Sync e pornit). Dacă serviciul a fost creat manual,
> pune `SPRING_PROFILES_ACTIVE=prod` și în Environment, din dashboard.

### DB_URL din Neon
Neon îți dă un connection string de forma `postgresql://user:parola@host/baza?sslmode=require`.
1. Ia varianta **directă**, fără `-pooler` în host: Flyway are nevoie de o conexiune normală.
2. Scoate `user:parola@` și pune `jdbc:` în față: `jdbc:postgresql://host/baza?sslmode=require`.
3. Userul merge în `DB_USERNAME`, parola în `DB_PASSWORD`.

Alege pentru proiectul Neon o regiune din UE, aproape de Frankfurt (regiunea serviciului Render).

### Parola de admin (ADMIN_PASSWORD)
Login-ul are rate limit (D-020: 5 eșecuri pe email + IP, 20 pe IP, blocare 15 minute),
dar parola de admin trebuie să fie tot **lungă și generată aleator**, nu aleasă de mână:
```bash
openssl rand -base64 32   # 44 de caractere; o pui în managerul de parole și în ADMIN_PASSWORD
```
- Aplicația refuză să pornească dacă `ADMIN_PASSWORD` lipsește sau are sub 12 caractere.
  Peste 72 de octeți bcrypt nu o acceptă și pornirea pică la fel. Mesajul numește
  variabila, niciodată valoarea.
- La crearea adminului, aplicația face hash-ul bcrypt cu același encoder ca la login.
  În baza de date ajunge doar hash-ul.

**Adminul se creează doar când tabelul `users` e gol**, adică la prima pornire.
Dacă schimbi `ADMIN_PASSWORD` mai târziu, **parola nouă nu se aplică singură**.
Ca să resetezi adminul:
1. În Neon (SQL Editor, baza aplicației): `delete from users where role = 'ADMIN';`
   (azi adminul e singurul utilizator).
2. Pe Render: **Manual Deploy → Restart service** (sau un deploy nou). La pornire,
   adminul se creează din nou din `ADMIN_EMAIL` + `ADMIN_PASSWORD`.

## Primul deploy (o singură dată)
1. Pe Render: **New → Blueprint**, alegi repo-ul `Mihai-Sandu-dev/p55-gdpr`, branch `main`.
   Render citește `render.yaml` și îți cere valorile celor 5 variabile cu `sync: false`.
2. Pune valorile de mai sus și pornește deploy-ul.
3. Verifică:
   - `https://gdportal.onrender.com/health` răspunde `200` cu `"status":"UP"`
     (aplicația și baza de date merg).
   - `https://gdportal.onrender.com/login` afișează formularul. Te loghezi cu adminul.
4. Verifică URL-ul serviciului în Render. Serviciul `gdportal` (din `render.yaml`) primește
   `https://gdportal.onrender.com` dacă numele e liber; altfel Render adaugă un sufix, iar
   atunci schimbi `HEALTH_URL` în `ops/keepalive/wrangler.toml`.

> **Serviciul vechi `p55-gdpr`.** Subdomeniul `onrender.com` se stabilește la crearea
> serviciului și nu se schimbă la redenumire. Dacă există deja un serviciu `p55-gdpr`,
> Blueprint-ul cu noul nume creează un serviciu nou `gdportal`: îi pui din nou cele 5
> variabile `sync: false`, apoi ștergi serviciul vechi, ca să nu consume orele gratuite.

## Deploy automat
Fiecare commit pe `main` (adică fiecare merge de PR) pornește un deploy nou **doar dacă
CI-ul e verde** (`autoDeployTrigger: checksPass`, D-010). CI-ul (`.github/workflows/ci.yml`)
rulează la fiecare push și PR:
1. `./mvnw -B verify`: testele pe Postgres real (Testcontainers);
2. `python3 docs/agents/tools/ledger-lint.py`;
3. auditul dependențelor Maven cu Trivy: un raport cu toate severitățile, apoi pică la
   orice vulnerabilitate **HIGH** sau **CRITICAL**.

> `checksPass` se aplică doar dacă serviciul e Blueprint și Render a sincronizat
> `render.yaml`. Dacă serviciul a fost creat manual: Settings → Build & Deploy →
> Auto-Deploy → **After CI Checks Pass**.

### Excepții la audit
O vulnerabilitate HIGH/CRITICAL acceptată (fără fix încă, cod neatins) merge în
`.trivyignore.yaml`, cu `statement` (motivul) și `expired_at` (data după care CI pică
din nou), **și** cu o explicație în `docs/agents/decisions/delivery.md` (D-010). Fără ambele, nu
se acceptă.

## Smoke test pe live
După fiecare deploy, din shell-ul tău (credențialele vin doar din mediu, niciodată din repo):
```bash
read -rs -p 'ADMIN_PASSWORD: ' ADMIN_PASSWORD; echo; export ADMIN_PASSWORD
export ADMIN_EMAIL=<emailul adminului>
scripts/smoke.sh https://gdportal.onrender.com
```
Scrie `PASS`/`FAIL` pe câte o linie: `/health` 200, `/health/liveness` 200, `/login` 200,
`/` fără login → redirect la `/login`, login-ul adminului → redirect la `/`. Iese cu 1
dacă pică ceva. Parola ajunge la `curl` pe stdin, deci nu apare în `ps` și nici în output.
Prima cerere poate aștepta până la 90 s dacă serviciul doarme.

## Keep-alive: Cloudflare Worker
Serviciul gratuit adoarme după 15 minute fără trafic. Worker-ul din `ops/keepalive/`
îl ține treaz, ca job-urile programate (alertele de termen) să ruleze.

- Cron la fiecare 10 minute (`*/10 * * * *`), care face GET pe **`/health/liveness`**.
- `/health/liveness` **nu atinge baza de date**, deci Neon poate adormi și nu consumă
  ore de compute. `/health` rămâne verificarea completă, cu DB: o folosesc Render și oamenii.
- `wrangler.toml` conține doar URL-ul public, fără niciun secret.
- ~744 h/lună, sub limita de 750 h a planului gratuit Render.

> **Atenție: oprește întâi Worker-ul de keep-alive al P07.** Orele gratuite Render
> (750 h/lună) sunt pe workspace. Două servicii ținute treze 24/7 pe același workspace
> depășesc limita.

Publicarea (o faci tu):
```bash
cd ops/keepalive
# dacă URL-ul serviciului diferă de cel din wrangler.toml, schimbă HEALTH_URL
npx wrangler login
npx wrangler deploy
```
Din Windows, dacă repo-ul e în WSL, deploy-ul se face din PowerShell, cu calea UNC spre config:
```powershell
npx wrangler login
npx wrangler deploy --config "<cale UNC>\wrangler.toml"
# <cale UNC> = folderul ops\keepalive din WSL, de forma \\wsl.localhost\<distro>\<cale-repo>\ops\keepalive
```
Worker-ul n-are adresă publică: `workers_dev = false` în `wrangler.toml` oprește adresa
`*.workers.dev` la deploy. Worker-ul n-are nici handler `fetch`, deci rulează doar din cron.
Verifică în dashboard-ul Cloudflare (Workers → gdportal-keepalive → Logs) că rulările cron reușesc.
Dacă mai există Worker-ul vechi `p55-keepalive`, șterge-l din dashboard: ar pinga în continuare
URL-ul vechi.

## Local
```bash
docker compose up -d db          # Postgres 17 pe 127.0.0.1:5432 (trust auth, doar local)
export DB_URL=jdbc:postgresql://localhost:5432/p55 DB_USERNAME=p55
export DB_PASSWORD=<orice-text>  # trust auth îl ignoră, dar variabila e obligatorie
export ADMIN_EMAIL=<email> ADMIN_PASSWORD="$(openssl rand -base64 32)"
./mvnw spring-boot:run           # http://localhost:8080
```
Testele (`./mvnw -B test`) au nevoie doar de Docker pornit: își iau singure un Postgres
(Testcontainers) și generează un admin de test la fiecare rulare.

## Rollback
Pe Render: serviciu → **Events** → un deploy anterior reușit → **Rollback**. Atenție:
migrările Flyway deja aplicate nu se anulează. O migrare greșită se repară cu o migrare
nouă, nu prin editarea celei vechi.
