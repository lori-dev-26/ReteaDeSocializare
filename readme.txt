LABORATOR 4 - Refactorizare in stil Java 8

Aplicatia face la fel ca la laboratorul 3.
Am rulat 9 scenarii pe codul din lab 3 si pe cel nou (FILE, MEMORY, DATABASE, tip invalid,
fisiere corupte, fisier lipsa, proprietate lipsa, retea mai mare): rezultatele sunt identice.
Singura diferenta: la pornire se afiseaza FileRepository in loc de UtilizatorFileRepository.

1. Interfete functionale folosite
- Validator: @FunctionalInterface + andThen. In Main, regula "cel mult 50 de caractere" e o lambda
  compusa cu UtilizatorValidator (neschimbat).
- Predicate: Repository.findAll(Predicate), CriteriiUtilizator, Service.cautaUtilizatori.
  Criteriile despre prieteni primesc functia "numar de prieteni" (service::numarPrieteni),
  pentru ca Utilizator nu isi retine prietenii.
- Function: FileRepository (linie <-> entitate), RepositoryFactory (tip -> repository).
- Runnable: meniul din ConsoleUI (Map<String, Runnable>), in loc de switch.
- Comparator: Comparator.comparingInt la cea mai sociabila comunitate.

2. Referinte la metode
- statica: FormateFisier::utilizatorDinLinie
- obiect anume: System.out::println, prietenii::delete, service::numarPrieteni
- obiect oarecare: Prietenie::getId, Entity::getId
- constructor: InMemoryRepository::new, TreeMap::new

3. Bucle inlocuite (inainte -> dupa)
Service.stergeUtilizator   | 2 x for                    | findAll(filtru) -> map -> forEach
Service.urmatorulId        | for cu max                 | mapToLong -> max -> orElse
Service.listaAdiacenta     | 2 x for                    | filter, flatMap, collect(groupingBy, toMap)
Service.comunitati         | for + lista exterioara     | map(dfs) -> filter -> toList
Service.dfs                | for-each pe vecini         | filter(nevizitat) -> forEach
Service.celMaiSociabila    | for + comparatie manuala   | map -> max(comparingInt) -> Optional
FileRepository.loadData    | while(readLine)            | Files.lines + IntStream.range + forEach
FileRepository.writeData   | for + BufferedWriter       | stream -> map(formatter) -> Files.write
ConsoleUI (afisari)        | for-each                   | stream -> map -> forEach(println)
ConsoleUI.run              | switch                     | Map<String, Runnable>
RepositoryFactory          | 2 x switch                 | Map<RepositoryType, Function>

4. Alegeri
- Optional in Repository: am pastrat null (ca in lab 3), pentru ca schimbarea ar fi atins toate
  implementarile si semnificatia lui save/update. Optional se foloseste in service si UI
  (cautaUtilizator, celMaiSociabilaComunitate, orElseThrow, orElse, ifPresentOrElse).
- Template Method vs Function: am ales Function. Un singur FileRepository in loc de doua subclase
  si AbstractFileRepository; formatul liniilor sta in FormateFisier, folosit prin referinte la metode.

5. Bucle pastrate
- Service.extinde: backtracking pentru cel mai lung drum (starea comuna se modifica si se
  restaureaza la fiecare pas; cu stream-uri ar fi mai greu de citit).
- ConsoleUI.run: while(true) este bucla meniului, nu parcurge o colectie.