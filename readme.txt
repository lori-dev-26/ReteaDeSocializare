1. Factory

RepositoryFactory este singura clasa care face new pe repository-uri concrete. Citeste tipul de
persistenta din config.properties si intoarce repository-urile ca Repository, deci Service, UI si Main
nu depind de clasele concrete.

2. Fisier lipsa si linii corupte

!!Daca fisierul lipseste, repository-ul porneste gol si fisierul se creeaza la prima salvare.
Daca o linie e gresita, incarcarea se opreste cu un RepositoryException (fisier, linie, motiv) si Main
afiseaza mesajul. Asa nu lucram cu date incomplete si nu stergem linii la salvare.

3. Validarea

Se face in repository, la save si update, cu un Validator primit prin constructor.

4. Simple Factory vs Abstract Factory

Am folosit Simple Factory (un switch pe tip): simplu, dar la un tip nou trebuie modificat, deci nu respecta OCP.
Abstract Factory (o clasa pentru fiecare tip) respecta OCP, dar are mai multe clase.

5. Principii si sabloane

DIP: Service, UI si Main depind de interfata Repository.
OCP: o regula noua de validare este o clasa noua de tip Validator.
SRP: fiecare clasa are un singur rol.
LSP: orice repository poate fi folosit oriunde se cere un Repository.

Factory: RepositoryFactory.
Template Method: AbstractFileRepository, subclasele implementeaza extractEntity si createEntityAsString.
Strategy: Validator, dat repository-ului prin constructor.
Decorator: BufferedReader peste FileReader (si BufferedWriter peste FileWriter).