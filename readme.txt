LABORATOR 5 - Baza de date PostgreSQL

Pornire
1. Creez baza socialnetwork si rulez schema.sql.
2. Copiez config.example.properties in src/main/resources/config.properties si pun user-ul
   si parola mea. config.properties este in .gitignore.
3. In config.properties aleg persistenta cu repository.type = DATABASE, FILE sau MEMORY.

Stergerea unui utilizator
Cheile straine au ON DELETE CASCADE, deci prieteniile unui utilizator sters dispar din baza
de date. Am pastrat si stergerea din Service.stergeUtilizator, pentru FILE si MEMORY, unde
nu exista cascada.

Id-ul utilizatorilor
Service creeaza utilizatorul fara id. La save, baza de date alege id-ul (GENERATED ALWAYS
AS IDENTITY), iar repository-ul il citeste cu getGeneratedKeys(). La FILE si MEMORY id-ul
este cel mai mare id + 1.

Interogari
Folosesc doar PreparedStatement cu ?, fara concatenare. Conexiunea, PreparedStatement-ul si
ResultSet-ul sunt in try-with-resources.

Erori
SQLException devine RepositoryException (clasa DbErrors), cu mesaje diferite pentru server
oprit, utilizator inexistent si regula incalcata. In consola se afiseaza doar mesajul.

Validari schimbate
Am scos regula "doar litere" din Main si interzicerea lui ';' din UtilizatorValidator.
In Main am adaugat regula ca numele sa nu contina cifre.

Laborator 6 - Paginare
Lista utilizatorilor si lista prietenilor unui utilizator se afiseaza pe pagini, doar cu
repository.type = DATABASE. Marimea paginii este page.size din config.properties (implicit
5). Sub lista apare "Pagina x din y". Paginile se taie in SQL cu ORDER BY id LIMIT ? OFFSET ?,
iar totalul vine dintr-un count(*). Service arunca IllegalArgumentException pentru
pageNumber < 0 sau pageSize <= 0, iar o pagina dupa ultima este goala.

Laborator 7 - Interfata grafica JavaFX si cereri de prietenie
Pornire: dupa schema.sql rulez friend_requests.sql, apoi ./gradlew run. Clasa de pornire
este app.StartApplication (Main si ConsoleUI au fost scoase). Aplicatia merge doar cu
repository.type = DATABASE, pentru ca cererile se salveaza doar in baza de date.
Configurare: build.gradle.kts are pluginul org.openjfx.javafxplugin (javafx.controls si
javafx.fxml), iar module-info.java deschide pachetul controller catre javafx.fxml.
Ferestrele sunt in src/main/resources/views.
Arhitectura: StartApplication face repository-urile cu RepositoryFactory, apoi service-urile,
si le da controllerului prin setServices. Service si CererePrietenieService sunt Observable
si trimit un EntityChangeEvent dupa fiecare modificare. UtilizatoriController este Observer
si reincarca listele. Controllerele nu au SQL.
Fereastra principala: utilizatorii pe pagini, cu "Pagina x din y". Adaugarea si modificarea
se fac in EditUtilizatorController (primeste utilizatorul selectat sau null). Stergerea cere
confirmare. Utilizatorul selectat este utilizatorul curent: ii apar prietenii (paginat) si
cererile primite, cu Accepta / Respinge, si poate trimite o cerere altui utilizator.
Cereri: CererePrietenie(id, from, to, status, date), cu StatusCerere (PENDING, APPROVED,
REJECTED), salvata in friend_requests prin CererePrietenieDbRepository. Regulile sunt in
CererePrietenieService: nu catre sine, nu catre un prieten, nu daca exista deja o cerere
PENDING intre cei doi, doar destinatarul raspunde, o singura data. La APPROVED se salveaza
prietenia.
Erori: ValidationException, ServiceException, RepositoryException si
IllegalArgumentException se afiseaza cu MessageAlert.