# P55 · Portal de cereri GDPR (acces / ștergere) cu termene și audit

Sursa: Catalog de proiecte · Web Avansat · Anul 3, fișa P55 (copiată fără modificări de conținut).

Categoria E · Integrări & fișiere · Dificultate ★★★★ · Efort estimat ~36h · Runda 2 · 1 student

Pe scurt: portal prin care o organizație reală primește și rezolvă cererile persoanelor
vizate (acces la date, rectificare, ștergere, portabilitate): verificarea identității,
colectarea datelor din minim două sisteme, pachet de export, ștergere cu excepții
legale, termene de 30 de zile cu prelungire și jurnal complet.

## 🧑 Input uman obligatoriu

O organizație reală care are date personale în mai multe locuri (o firmă mică cu CRM + facturare, un ONG cu
membri + newsletter, un cabinet, o sală de sport — poate fi și clientul tău din P1, al unui coleg). Interviu cu
responsabilul (de multe ori patronul): unde sunt datele, ce a făcut când a primit o cerere (sau ce ar face), ce
trebuie păstrat legal (facturi, contracte). Obții lista reală a sistemelor și a categoriilor de date. Minim un sistem
real conectat (export / API) în afara DB-ului propriu. INTERVIEW.md + SYSTEMS.md.

## Context real


Un client scrie "vreau să știu ce date aveți despre mine și să le ștergeți". Firma are
datele în 5 locuri, nu știe ce are voie să șteargă (facturile nu), nu știe că are 30 de zile și
răspunde după 45 cu un email vag. Amenzile sunt reale, iar un portal corect e rar.

## Cerințe funcționale (must)


- Depunere de cerere publică (fără cont): tip (acces, rectificare, ștergere,
portabilitate, opoziție), identificatori (email, telefon, nr. client), text liber;
confirmare cu număr de cerere.
- Verificarea identității proporțională: confirmare prin email-ul / telefonul din
evidențe, întrebări de verificare din date existente, sau document pentru cazuri
incerte; pașii și decizia sunt în jurnal.
- Inventar de sisteme: fiecare sistem are conector (DB proprie, export CSV al
unui CRM, API-ul unei aplicații, un mailer) care răspunde la "ce date ai despre
identificatorul X" și "șterge / anonimizează X"; rezultatele sunt agregate per
cerere.
- Acces / portabilitate: pachet generat (JSON structurat + PDF lizibil + ZIP), cu
lista sistemelor consultate și a celor care nu au răspuns; livrat prin link sigur cu
expirare.
- Ștergere: plan de ștergere per sistem cu excepții legale (facturi păstrate N ani,
contracte în derulare), aplicat după aprobare, cu dovadă (ce s-a șters, ce s-a
anonimizat, ce s-a păstrat și de ce) trimisă solicitantului.
- Termene: 30 de zile calendaristice de la primire (cu regulă pentru identitate
neverificată), prelungire motivată cu notificarea solicitantului, alerte la 20 / 25 /
29 de zile, raport de conformitate.
- Jurnal de audit append-only pentru fiecare pas și export al dosarului cererii.
- Registru al cererilor și statistici (tipuri, durată medie, sisteme problematice);
roluri: solicitant (link), operator, responsabil (aprobare), admin.

## Cerințe tehnice specifice


- Conectorii implementează o interfață comună (find / export / erase), fiecare cu
teste pe fixtures; un conector picat nu blochează cererea, dar apare în raport.
- Ștergerea e idempotentă și verificabilă (o a doua rulare raportează "nimic de
șters"); anonimizarea e ireversibilă și testată (nu mai poți găsi persoana).
- Pachetul de export nu conține date ale altor persoane (test pe un caz cu date
partajate: o comandă cu doi destinatari).
- Termenele sunt calculate pe server, în zile calendaristice, cu teste la granițe.

## 🌀 Twist: ștergi fără să ștergi ce trebuie păstrat, și nu scurgi date despre alții

Ștergerea nu e DELETE: factura rămâne 10 ani (cu datele de facturare), dar contul, newsletterul și istoricul de
navigare dispar; o comandă cu doi destinatari se anonimizează doar pentru unul; un backup de săptămâna
trecută încă are datele (documentezi politica). Pachetul de acces trebuie să conțină tot ce are organizația
despre persoană (inclusiv log-uri, note interne despre ea) și nimic despre altcineva. Verificarea identității
trebuie să nu devină o cale de a afla dacă o persoană e client ("nu avem date despre acest email" scurge
informație): răspunsurile sunt uniforme până la verificare. Regulile de retenție le iei din interviu și le modelezi
ca date.

## Variabilele tale


- Organizația reală și sistemele ei conectate.
- Regulile de retenție și excepțiile legale pe care le-ai modelat.
- Metoda de verificare a identității și justificarea ei.

## ✅ Definition of Done

- Minim 2 sisteme reale (DB proprie + unul extern) răspund la o cerere de acces pe live; pachetul generat a
fost verificat cu responsabilul.
- Ștergerea respectă excepțiile de retenție și e idempotentă (teste).
- Testul "nu scurgi date despre alții" trece pe cazul cu date partajate.
- Termenele și alertele au teste la granițe; o cerere reală sau simulată a parcurs tot fluxul.
- Responsabilul a văzut raportul de conformitate; feedback-ul e în INTERVIEW.md.

## La susținere te întrebăm


- Un client cere ștergerea; are 3 facturi din 2024 și un abonament activ la
newsletter: ce ștergi, ce anonimizezi, ce păstrezi și cum îi explici?
- De ce răspunzi la fel la o cerere pentru un email care nu există în evidențe?
- Un conector nu răspunde de 3 zile: ce se întâmplă cu termenul și cu pachetul?
