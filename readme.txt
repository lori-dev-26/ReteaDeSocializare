LABORATOR 5 - Baza de date PostgreSQL

Pornire
1. Creez baza socialnetwork si rulez schema.sql.
2. Copiez config.example.properties in src/main/resources/config.properties si pun user-ul
   si parola mea. config.properties este in .gitignore.
3. In config.properties alegem persistenta cu repository.type = DATABASE, FILE sau MEMORY.

Stergerea unui utilizator
Am folosit ON DELETE CASCADE pe cheile straine, deci cand sterg un utilizator, prieteniile
lui dispar si din baza de date. Am lasat si stergerea din Service.stergeUtilizator, pentru
ca aplicatia merge si cu FILE si MEMORY, unde nu exista cascada.

Id-ul utilizatorilor
Service creeaza utilizatorul fara id. La save, baza de date alege id-ul (GENERATED ALWAYS
AS IDENTITY) si repository-ul il citeste cu getGeneratedKeys() si il pune pe obiect.
La FILE si MEMORY id-ul este cel mai mare id + 1.

Interogari
Folosesc doar PreparedStatement cu ?, fara concatenare, deci numele
'); DROP TABLE users; -- se salveaza ca text obisnuit. Conexiunea, PreparedStatement-ul
si ResultSet-ul sunt in try-with-resources.

Erori
SQLException o transform in RepositoryException (clasa DbErrors), cu mesaje diferite pentru
server oprit, utilizator inexistent si regula incalcata. In consola se afiseaza doar mesajul.

Validari schimbate
Am scos regula "doar litere" din Main si interzicerea lui ';' din UtilizatorValidator
(era doar pentru fisier, acum se verifica la scrierea in fisier). In Main am adaugat
regula ca numele sa nu contina cifre.

Laborator 6 - Paginare
Lista utilizatorilor (optiunea 1) si lista prietenilor unui utilizator (optiunea 9) se
afiseaza pe pagini, doar cu repository.type = DATABASE. Marimea paginii este page.size din
config.properties (implicit 5). Navigarea se face cu n (urmatoarea), p (anterioara) si 0
(inapoi), iar sub lista apare "Pagina x din y". Paginile se taie in SQL cu ORDER BY id
LIMIT ? OFFSET ?, iar totalul vine dintr-un count(*) pe aceeasi conexiune. Prietenii unui
utilizator se iau cu un singur SELECT cu JOIN pe users si id1 = ? OR id2 = ?. Service arunca
IllegalArgumentException pentru pageNumber < 0 sau pageSize <= 0, iar o pagina dupa ultima
este goala. La FILE si MEMORY optiunea 1 afiseaza toata lista, iar optiunea 9 spune ca
paginarea nu e suportata.