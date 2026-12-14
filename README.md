# Renginių rezervavimo sistema

Renginių rezervavimo sistema – mokomasis VIKO projektas, skirtas renginių peržiūrai, naudotojų registracijai ir prisijungimui bei renginių rezervacijai. Backend dalis realizuota naudojant Java 21 ir Spring Boot. Renginių informacija gaunama iš Ticketmaster API, o naudotojų, renginių ir rezervacijų duomenys saugomi H2 duomenų bazėje.

> **Projekto paskirtis:** mokomasis projektas, skirtas demonstravimui ir mokymuisi.

## Funkcionalumas

- Naudotojų registracija.
- Naudotojų prisijungimas ir JWT žetono generavimas.
- Viešas renginių sąrašo gavimas iš Ticketmaster API.
- Autentifikuoto naudotojo renginio rezervacija.
- Rezervacijų ir rezervuotų vietų skaičiaus saugojimas duomenų bazėje.
- API atsakymų pateikimas naudojant DTO ir mapper klases.

## Technologijos

| Technologija | Paskirtis |
|---|---|
| Java 21 | Programavimo kalba |
| Spring Boot 4.0.7 | Backend karkasas |
| Maven Wrapper | Priklausomybių ir build valdymas |
| Spring Data JPA / Hibernate | Duomenų saugojimas ir ORM |
| H2 Database | Pagrindinė duomenų bazė ir testinė In-Memory duomenų bazė |
| Spring Security | API apsauga |
| JWT (jjwt) | Žetonais paremta autentifikacija |
| Jersey / Jakarta REST | REST API galiniai taškai |
| Ticketmaster API | Išorinis renginių duomenų šaltinis |
| JUnit 5, Mockito, AssertJ | Vienetų testavimas |
| Spring Boot Test | Integracinis testavimas |
| Cucumber, Gherkin, REST Assured | BDD ir API scenarijai |
| Postman | Rankinė API patikra |
| JaCoCo | Kodo padengimo matavimas |
| GitHub Actions | CI automatizacija |

## Projekto struktūra

```text
Renginiu-rezervavimo-sistema/
├── .github/
│   └── workflows/
│       └── backend-ci.yml
├── backend/
│   └── eventsystem/
│       ├── src/
│       │   ├── main/
│       │   └── test/
│       ├── mvnw
│       ├── mvnw.cmd
│       └── pom.xml
├── docs/
├── frontend/
├── QUALITY_STRATEGY.md
└── README.md
```

## Komanda ir atsakomybės

Projektą atlieka 2 studentai. Prieš pateikiant darbą būtina užpildyti tikrus komandos narių vardus ir faktiškai atliktų darbų pasiskirstymą.

| Komandos narys | Atsakomybės |
|---|---|
| `[Studento 1 vardas pavardė]` | `[Įrašyti faktiškai atliktus darbus]` |
| `[Studento 2 vardas pavardė]` | `[Įrašyti faktiškai atliktus darbus]` |

## Reikalavimai aplinkai

- Java Development Kit (JDK) 21.
- Git.
- Interneto ryšys Maven priklausomybėms atsisiųsti ir Ticketmaster API naudoti.
- Maven atskirai diegti nereikia – naudojamas projekte esantis Maven Wrapper.

Patikrinti Java versiją:

```bash
java -version
```

## Projekto paleidimas

Nukopijuokite saugyklą ir pereikite į backend katalogą:

```bash
git clone https://github.com/Gurar/Renginiu-rezervavimo-sistema.git
cd Renginiu-rezervavimo-sistema/backend/eventsystem
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
chmod +x ./mvnw
./mvnw spring-boot:run
```

Backend pagal numatytąją Spring Boot konfigūraciją paleidžiamas adresu `http://localhost:8080`.

### Ticketmaster API raktas

Renginių gavimui iš Ticketmaster API reikalingas `TICKETMASTER_API_KEY` aplinkos kintamasis.

Windows PowerShell:

```powershell
$env:TICKETMASTER_API_KEY="JUSU_TICKETMASTER_API_RAKTAS"
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
export TICKETMASTER_API_KEY="JUSU_TICKETMASTER_API_RAKTAS"
./mvnw spring-boot:run
```

Niekada neįkelkite tikro API rakto į GitHub saugyklą.

## Duomenų bazė

Pagrindinė aplikacija naudoja H2 File-Based duomenų bazę. H2 Console adresas:

```text
http://localhost:8080/h2-console
```

Prisijungimo parametrai pagal aplikacijos konfigūraciją:

| Parametras | Reikšmė |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:file:./data/eventsystem` |
| User Name | `sa` |
| Password | Tuščias |

Automatiniuose testuose naudojamas atskiras H2 In-Memory testinis profilis.

## Testų vykdymas

Komandas vykdykite iš `backend/eventsystem/` katalogo.

Windows PowerShell:

```powershell
# Unit ir Integration testai
.\mvnw.cmd clean test -Dspring.profiles.active=test

# Pilnas Maven verify ciklas
.\mvnw.cmd clean verify -Dspring.profiles.active=test
```

Linux / macOS:

```bash
# Unit ir Integration testai
./mvnw clean test -Dspring.profiles.active=test

# Pilnas Maven verify ciklas
./mvnw clean verify -Dspring.profiles.active=test
```

Testų rezultatai saugomi:

```text
target/surefire-reports/
```

Projekte taip pat aprašyti Cucumber scenarijai. `CucumberTestRunner` vykdymas šiuo metu nėra integruotas į standartinį Maven / CI procesą, todėl Cucumber scenarijus reikia paleisti atskirai pagal projekto konfigūraciją. Postman kolekcija naudojama papildomai rankinei API patikrai.

## Kodo padengimo ataskaita (JaCoCo)

JaCoCo HTML ataskaita generuojama vykdant:

```bash
.\mvnw.cmd clean verify -Dspring.profiles.active=test
```

Ataskaitos vieta:

```text
target/site/jacoco/index.html
```

Pagal naujausią pateiktą JaCoCo ataskaitą užfiksuoti rezultatai:

| Rodiklis | Padengimas |
|---|---:|
| Instructions | **85 %** |
| Branches | **82 %** |
| Lines | **86 %** |
| Methods | **88 %** |
| Classes | **91 %** |

Paketų padengimas:

| Paketas | Padengimas |
|---|---:|
| `security` | 88 % |
| `resource` | 23 % |
| `mapper` | 73 % |
| `dto` | 81 % |
| `service` | 97 % |
| `model` | 97 % |
| `client` | 91 % |
| `client.response` | 96 % |
| `config` | 100 % |
| `exception` | 100 % |

Dviejų studentų grupei projekto užduotyje nustatytas tikslas – ne mažiau kaip 75 % kodo padengimo arba bent 35 prasmingi Unit testai. Naujausioje pateiktoje ataskaitoje Instructions padengimas šį procentinį tikslą viršija. Rezultatai gali keistis papildžius testus.

## CI automatizacija (GitHub Actions)

GitHub Actions konfigūracijos failas:

```text
.github/workflows/backend-ci.yml
```

Pagal projekto dokumentaciją workflow paleidžiamas po `push` arba `pull_request`, paruošia Java 21 aplinką, vykdo Maven `clean verify` ir įkelia JaCoCo ataskaitą kaip artefaktą.

**Svarbu:** prieš galutinį pateikimą patikrinkite tikrą workflow konfigūraciją ir naujausią GitHub Actions vykdymą. CI duomenų bazės konfigūraciją README reikia aprašyti tiksliai taip, kaip ji nustatyta workflow faile.

GitHub saugykla: https://github.com/Gurar/Renginiu-rezervavimo-sistema

### Paskutinio CI vykdymo įrodymas

Prieš pateikdami dokumentaciją įkelkite naujausio sėkmingo GitHub Actions vykdymo ekrano kopiją, kurioje matyti `Backend Tests` darbo sėkmingas užbaigimas. Taip pat pridėkite JaCoCo ataskaitos arba atsisiųsto artefakto ekrano kopiją.

`[ČIA ĮKELTI GITHUB ACTIONS SĖKMINGO VYKDYMO EKRANO KOPIJĄ]`

## Testavimo strategija

Rizikomis pagrįstas testavimas ir testų piramidė aprašyti atskirame faile [`QUALITY_STRATEGY.md`](QUALITY_STRATEGY.md).
