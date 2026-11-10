package ui;

import domain.Prietenie;
import domain.Utilizator;
import repository.RepositoryException;
import service.Service;
import service.ServiceException;
import validation.ValidationException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Service service;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * @param service service aplicatiei
     */
    public ConsoleUI(Service service) {
        this.service = service;
    }

    public void run() {
        while (true) {
            afiseazaMeniu();
            String optiune = citesteLinie("Optiune: ");
            if (optiune == null) {
                return;
            }

            try {
                switch (optiune.trim()) {
                    case "1":
                        afiseazaUtilizatori();
                        break;
                    case "2":
                        adaugaUtilizator();
                        break;
                    case "3":
                        stergeUtilizator();
                        break;
                    case "4":
                        afiseazaPrietenii();
                        break;
                    case "5":
                        adaugaPrieten();
                        break;
                    case "6":
                        stergePrieten();
                        break;
                    case "7":
                        afiseazaNumarComunitati();
                        break;
                    case "8":
                        afiseazaCeaMaiSociabilaComunitate();
                        break;
                    case "0":
                        System.out.println("La revedere!");
                        return;
                    default:
                        System.out.println("Optiune invalida.");
                }
            } catch (ValidationException | ServiceException e) {
                System.out.println("Eroare: " + e.getMessage());
            } catch (RepositoryException e) {
                System.out.println("Eroare de persistenta: " + e.getMessage());
                if (e.getCause() != null) {
                    System.out.println("  Cauza: " + e.getCause());
                }
            } catch (UnsupportedOperationException e) {
                System.out.println("Operatie nesuportata: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Eroare: id-ul trebuie sa fie un numar intreg.");
            }
        }
    }

    private void afiseazaMeniu() {
        System.out.println();
        System.out.println("===== Retea de socializare =====");
        System.out.println("1. Afiseaza utilizatorii");
        System.out.println("2. Adauga utilizator");
        System.out.println("3. Sterge utilizator");
        System.out.println("4. Afiseaza prieteniile");
        System.out.println("5. Adauga prietenie");
        System.out.println("6. Sterge prietenie");
        System.out.println("7. Afiseaza numarul de comunitati");
        System.out.println("8. Afiseaza cea mai sociabila comunitate");
        System.out.println("0. Iesire");
    }

    private void afiseazaUtilizatori() {
        System.out.println("Utilizatori:");
        boolean amAfisat = false;

        for (Utilizator u : service.getUtilizatori()) {
            System.out.println("  " + descriere(u));
            amAfisat = true;
        }

        if (!amAfisat) {
            System.out.println("  (niciun utilizator)");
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
        boolean amAfisat = false;

        for (Prietenie p : service.getPrietenii()) {
            System.out.println("  " + nume(p.getIdUtilizator1()) + " si " + nume(p.getIdUtilizator2())
                    + "  (din " + p.getData().format(FORMAT_DATA) + ")");
            amAfisat = true;
        }

        if (!amAfisat) {
            System.out.println("  (nicio prietenie)");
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
        List<Long> comunitate = service.celMaiSociabilaComunitate();

        if (comunitate.isEmpty()) {
            System.out.println("Nu exista utilizatori in retea.");
            return;
        }

        List<Long> drum = service.celMaiLungDrum(comunitate);

        System.out.println("Cea mai sociabila comunitate (" + comunitate.size()
                + " membri, cel mai lung drum: " + (drum.size() - 1) + " prietenii):");

        System.out.println("  Membri:");
        for (Long id : comunitate) {
            System.out.println("    " + nume(id));
        }

        StringBuilder text = new StringBuilder();

        for (Long id : drum) {
            if (text.length() > 0) {
                text.append(" | ");
            }
            text.append(nume(id));
        }

        System.out.println("  Drum: " + text);
    }

    private String descriere(Utilizator u) {
        return "[" + u.getId() + "] " + u.getPrenume() + " " + u.getNume();
    }

    private String nume(Long id) {
        Utilizator u = service.cautaUtilizator(id);
        return u == null ? "#" + id : u.getPrenume() + " " + u.getNume();
    }

    private Long citesteId(String mesaj) {
        String text = citesteLinie(mesaj);
        return Long.parseLong(text == null ? "" : text.trim());
    }

    private String citesteLinie(String mesaj) {
        System.out.print(mesaj);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}