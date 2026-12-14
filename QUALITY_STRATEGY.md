# QUALITY_STRATEGY.md – Event Reservation System

## 1. Rizika remtas testavimas (Risk-Based Testing)

Šiame projekte didžiausias testavimo dėmesys skiriamas trims sistemos dalims, kurių sutrikimai turėtų didžiausią poveikį sistemos saugumui, duomenų teisingumui ir pagrindinių funkcijų veikimui.

| Kritinė sistemos dalis / rizika | Galimas poveikis | Kaip testuojama? |
|---|---|---|
| **1. Vartotojų autentifikacija ir autorizacija (JWT)** | Netinkamai patikrinus JWT žetoną, neautorizuotas vartotojas galėtų pasiekti apsaugotus API galinius taškus. | Tikrinamas teisingo ir neteisingo JWT žetono apdorojimas, žetono galiojimo laikas, `Authorization` antraštė, užklausos be žetono ir netinkamas jos formatas. Naudojami `JwtUtilTest`, `AuthJwtTokenFilterTest`, `AuthenticationServicesTest` ir prisijungimo scenarijus `02_signin.feature`. |
| **2. Renginių rezervacijos ir laisvų vietų kontrolė (Overbooking)** | Sistema gali patvirtinti daugiau rezervacijų, nei renginyje yra laisvų vietų, todėl duomenų bazėje atsirastų neteisingi rezervacijų duomenys. | Tikrinama sėkminga rezervacija, rezervacija į pilną arba neegzistuojantį renginį ir laisvų vietų patikra prieš išsaugant rezervaciją. Naudojami `ReservationServiceTest`, `ServiceIntegrationTest` ir `04_reservation.feature`. Vienalaikių rezervacijų apsauga ir jos testavimas nurodomi kaip tolesnio tobulinimo užduotis. |
| **3. Išorinė Ticketmaster API integracija** | Išorinio API sutrikimas, neteisingas arba tuščias atsakymas gali sutrikdyti renginių duomenų gavimą. | Imituojami sėkmingi ir klaidingi HTTP atsakymai, tikrinamas tuščio arba netinkamo atsakymo apdorojimas. Naudojami `TicketmasterClientTest`, `EventServiceTest` ir renginių scenarijus `03_event.feature`. |

Šios trys sritys pasirinktos todėl, kad JWT klaidos kelia saugumo riziką, rezervacijų klaidos gali pažeisti verslo logiką ir duomenų teisingumą, o Ticketmaster API sutrikimai gali sutrikdyti renginių funkcionalumą.

## 2. Testų piramidė (Test Pyramid)

Projekte naudojami trys pagrindiniai testavimo lygiai: Unit, Integration ir API / BDD. Kadangi šiame projekte testuojama backend sistema, UI ir E2E testai šioje strategijoje nenumatyti.

| Testavimo lygis | Įrankiai | Kas testuojama? | Vykdymas |
|---|---|---|---|
| **1. Unit testai (privalomi)** | JUnit 5, Mockito, AssertJ | Izoliuotai tikrinama pagrindinė verslo logika: `EventService`, `ReservationService`, `JwtUtil`, autentifikacijos paslaugos, mapperiai ir validacija. Priklausomybės, kai reikia, imituojamos su Mockito. | Vykdomi Maven testavimo metu ir CI procese. |
| **2. Integration testai** | Spring Boot Test, H2, MockRestServiceServer | Tikrinama kelių komponentų sąveika, repository ir duomenų bazės operacijos, Spring konfigūracija, saugumo filtrai bei Ticketmaster kliento sąveika su imituotu HTTP atsaku. | Vykdomi Maven testavimo metu ir CI procese. |
| **3. API / BDD testai** | Cucumber 7.18.1, Gherkin, REST Assured 7.0.0 | Tikrinami API scenarijai: registracija (`signup`), prisijungimas (`signin`), renginių gavimas (`event`) ir rezervacijos (`reservation`). Projekte aprašyta 13 Cucumber scenarijų. | Cucumber scenarijai šiuo metu paleidžiami atskirai / rankiniu būdu ir nėra integruoti į Maven CI vykdymą. |

Papildomai naudojama Postman kolekcija rankinei REST API patikrai. Ji padeda tikrinti užklausas, atsakymus, HTTP būsenos kodus ir JWT naudojimą, tačiau Postman vykdymas nėra Maven testų dalis ir nedidina JaCoCo kodo padengimo.

**UI / E2E testai:** šiame projekte jie nenumatyti, nes ši testavimo strategija apima backend dalį. Vartotojo sąsajos testavimas nėra aprašyto Unit, Integration ir API testų rinkinio dalis.
