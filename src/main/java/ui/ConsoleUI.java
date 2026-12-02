package ui;

import domain.Prietenie;
import domain.Utilizator;
import repository.RepositoryException;
import service.Service;
import service.ServiceException;
import util.paging.Page;
import validation.ValidationException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ConsoleUI {
    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Service service;
    private final int pageSize;
    private final Scanner scanner = new Scanner(System.in);

    private final Map<String, Runnable> comenzi = Map.of(
            "1", this::afiseazaUtilizatori,
            "2", this::adaugaUtilizator,
            "3", this::stergeUtilizator,
            "4", this::afiseazaPrietenii,
            "5", this::adaugaPrieten,
            "6", this::stergePrieten,
            "7", this::afiseazaNumarComunitati,
            "8", this::afiseazaCeaMaiSociabilaComunitate,
            "9", this::afiseazaPrieteniiUnuiUtilizator);

    public ConsoleUI(Service service, int pageSize) {
        this.service = service;
        this.pageSize = pageSize;
    }

    public void run() {
        while (true) {
            afiseazaMeniu();
            String optiune = citesteLinie("Optiune: ");
            if (optiune == null) {
                return;
            }

            try {
                String cheie = optiune.trim();
                if (cheie.equals("0")) {
                    System.out.println("La revedere!");
                    return;
                }
                Runnable comanda = comenzi.get(cheie);
                if (comanda == null) {
                    System.out.println("Eroare: Optiune invalida.");
                    continue;
                }
                comanda.run();
            } catch (ValidationException | ServiceException e) {
                System.out.println("Eroare: " + e.getMessage());
            } catch (RepositoryException e) {
                System.out.println("Eroare de persistenta: " + e.getMessage());
            } catch (UnsupportedOperationException e) {
                System.out.println("Operatie nesuportata: " + e.getMessage());
            }
        }
    }

    private void afiseazaMeniu() {
        System.out.println();
        List.of("===== Retea de socializare =====",
                "1. Afiseaza utilizatorii",
                "2. Adauga utilizator",
                "3. Sterge utilizator",
                "4. Afiseaza prieteniile",
                "5. Adauga prietenie",
                "6. Sterge prietenie",
                "7. Afiseaza numarul de comunitati",
                "8. Afiseaza cea mai sociabila comunitate",
                "9. Afiseaza prietenii unui utilizator cu paging",
                "0. Iesire").forEach(System.out::println);
    }

    private void afiseazaUtilizatori() {
        if (service.paginareDisponibila()) {
            navigheaza("Utilizatori", "(niciun utilizator)", pagina -> service.getUtilizatoriPePagina(pagina, pageSize));
            return;
        }
        System.out.println("Utilizatori:");
        List<Utilizator> lista = service.getUtilizatori();

        if (lista.isEmpty()) {
            System.out.println("  (niciun utilizator)");
        } else {
            lista.stream().map(u -> "  " + descriere(u)).forEach(System.out::println);
        }
    }

    private void afiseazaPrieteniiUnuiUtilizator() {
        Long id = citesteId("Id utilizator: ");
        navigheaza("Prietenii lui " + nume(id), "(nu are prieteni)",
                pagina -> service.getPrieteniPePagina(id, pagina, pageSize));
    }

    private void navigheaza(String titlu, String mesajGol, Function<Integer, Page<Utilizator>> incarca) {
        int pagina = 0;
        while (true) {
            Page<Utilizator> rezultat = incarca.apply(pagina);
            long total = Math.max(1, rezultat.totalPages(pageSize));
            System.out.println(titlu + ":");
            if (rezultat.elementsOnPage().isEmpty()) {
                System.out.println("  " + mesajGol);
            } else {
                rezultat.elementsOnPage().forEach(u -> System.out.println("  " + descriere(u)));
            }
            System.out.println("Pagina " + (pagina + 1) + " din " + total);

            String optiune = citesteLinie("[n] urmatoarea, [p] anterioara, [0] inapoi: ");
            if (optiune == null || optiune.trim().equals("0")) {
                return;
            }
            if (optiune.trim().equalsIgnoreCase("n") && pagina + 1 < total) {
                pagina++;
            } else if (optiune.trim().equalsIgnoreCase("p") && pagina > 0) {
                pagina--;
            }
        }
    }

    private void adaugaUtilizator() {
        String prenume = citesteLinie("Prenume: ");
        String nume = citesteLinie("Nume: ");

        Utilizator adaugat = service.adaugaUtilizator(prenume, nume);
        System.out.println("Utilizator adaugat: " + descriere(adaugat));
    }

    private void stergeUtilizator() {
        Long id = citesteId("Id utilizator de sters: ");
        Utilizator sters = service.stergeUtilizator(id);

        System.out.println("Utilizator sters (impreuna cu prieteniile lui): " + descriere(sters));
    }





    private void afiseazaPrietenii() {
        System.out.println("Prietenii:");
        List<Prietenie> lista = service.getPrietenii();

        if (lista.isEmpty()) {
            System.out.println("  (nicio prietenie)");
        } else {
            lista.stream()
                    .map(p -> "  " + nume(p.getIdUtilizator1()) + " si " + nume(p.getIdUtilizator2())
                            + "  (din " + p.getData().format(FORMAT_DATA) + ")")
                    .forEach(System.out::println);
        }
    }





    private void adaugaPrieten() {
        Long id1 = citesteId("Id primul utilizator: ");
        Long id2 = citesteId("Id al doilea utilizator: ");

        service.adaugaPrieten(id1, id2);
        System.out.println("Prietenie adaugata: " + nume(id1) + " si " + nume(id2));
    }

    private void stergePrieten() {
        Long id1 = citesteId("Id primul utilizator: ");
        Long id2 = citesteId("Id al doilea utilizator: ");

        service.stergePrieten(id1, id2);
        System.out.println("Prietenie stearsa: " + nume(id1) + " si " + nume(id2));
    }

    private void afiseazaNumarComunitati() {
        System.out.println("Numar de comunitati: " + service.numarComunitati());
    }

    private void afiseazaCeaMaiSociabilaComunitate() {
        service.celMaiSociabilaComunitate().ifPresentOrElse(
                this::afiseazaComunitatea,
                () -> System.out.println("Nu exista utilizatori in retea."));
    }

    private void afiseazaComunitatea(List<Long> comunitate) {
        List<Long> drum = service.celMaiLungDrum(comunitate);

        System.out.println("Cea mai sociabila comunitate (" + comunitate.size()
                + " membri, cel mai lung drum: " + (drum.size() - 1) + " prietenii):");

        System.out.println("  Membri:");
        comunitate.stream().map(id -> "    " + nume(id)).forEach(System.out::println);

        System.out.println("  Drum: " + drum.stream().map(this::nume).collect(Collectors.joining(" | ")));
    }

    private String descriere(Utilizator u) {
        return "[" + u.getId() + "] " + u.getPrenume() + " " + u.getNume();
    }

    private String nume(Long id) {
        return service.cautaUtilizator(id)
                .map(u -> u.getPrenume() + " " + u.getNume())
                .orElse("#" + id);
    }

    private Long citesteId(String mesaj) {
        String text = citesteLinie(mesaj);
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Id-ul nu poate fi gol.");
        }
        try {
            long id = Long.parseLong(text.trim());
            if (id < 0) {
                throw new ValidationException("Id-ul trebuie sa fie un numar nenegativ.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new ValidationException("Id-ul introdus nu este valid.");
        }
    }

    private String citesteLinie(String mesaj) {
        System.out.print(mesaj);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}