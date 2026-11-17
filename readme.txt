LABORATOR 5 - Baza de date PostgreSQL (JDBC)

PORNIRE
1. Creeaza baza socialnetwork si ruleaza schema.sql (tabelele users si friendships).
2. Copiaza config.example.properties ca src/main/resources/config.properties si pune
   db.user / db.password reale. Fisierul config.properties este in .gitignore.
3. repository.type = DATABASE | FILE | MEMORY comuta persistenta, fara alta modificare de cod.
4. Driverul org.postgresql:postgresql:42.7.7 este in build.gradle.kts. Rulare: Main.

1. STERGEREA UNUI UTILIZATOR: ON DELETE CASCADE + stergere explicita in service
Am pus ON DELETE CASCADE pe ambele chei straine, deci baza de date nu poate ramane cu
prietenii care arata spre un utilizator sters, oricine ar face stergerea (aplicatia, pgAdmin,
alt program). Am pastrat si stergerea explicita din Service.stergeUtilizator, pentru ca aplicatia
merge si cu FILE si MEMORY, iar acolo nu exista cascada. Cu DATABASE, cascada ramane plasa
de siguranta.

2. ID-UL UTILIZATORILOR ESTE GENERAT DE STOCARE
Service.adaugaUtilizator creeaza Utilizator cu id null. Repository-ul seteaza id-ul la save:
- DATABASE: GENERATED ALWAYS AS IDENTITY + RETURN_GENERATED_KEYS (getGeneratedKeys).
- MEMORY / FILE: generator max(id)+1, dat de RepositoryFactory.
UtilizatorValidator accepta id null (la update, repository-ul verifica separat ca id-ul exista).

3. SQL
- Doar PreparedStatement cu ?; valorile nu se concateneaza in text SQL, deci un nume cu
  '); DROP TABLE users; -- se salveaza ca text obisnuit.
- Connection / PreparedStatement / ResultSet sunt in try-with-resources.
- delete foloseste DELETE ... RETURNING (o singura interogare, atomic) si intoarce entitatea stearsa.
- Prieteniile se salveaza cu ON CONFLICT DO NOTHING; executeUpdate()==0 inseamna "exista deja".

4. VALIDARI MUTATE
Caracterul ';' nu mai e interzis in UtilizatorValidator: era o restrictie a formatului de fisier.
Acum e verificat doar la scrierea in fisier (FormateFisier). Regula "doar litere" din Main a fost
scoasa, ca sa se poata salva orice text in baza de date.

5. EXCEPTII
SQLException se impacheteaza in RepositoryException (clasa DbErrors, dupa SQLState): server oprit,
autentificare esuata, baza inexistenta, tabele lipsa, FK, unic, CHECK. UI afiseaza doar mesajul,
fara stack trace si fara catch (Exception).
