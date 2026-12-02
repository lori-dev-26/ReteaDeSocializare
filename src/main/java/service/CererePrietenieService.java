package service;

import domain.CererePrietenie;
import domain.Prietenie;
import domain.StatusCerere;
import domain.Tuple;
import domain.Utilizator;
import repository.Repository;
import util.events.ChangeEventType;
import util.events.EntityChangeEvent;
import util.observer.Observable;
import util.observer.Observer;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

//service nou pentru cereri; si el este Observable
public class CererePrietenieService implements Observable<EntityChangeEvent> {
    private final Repository<Long, Utilizator> utilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> prietenii;
    private final Repository<Long, CererePrietenie> cereri;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    public CererePrietenieService(Repository<Long, Utilizator> utilizatori,
                                  Repository<Tuple<Long, Long>, Prietenie> prietenii,
                                  Repository<Long, CererePrietenie> cereri) {
        this.utilizatori = utilizatori;
        this.prietenii = prietenii;
        this.cereri = cereri;
    }

    @Override
    public void addObserver(Observer<EntityChangeEvent> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<EntityChangeEvent> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(EntityChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }

    // regulile la trimitere: nu catre sine, nu catre un prieten, nu daca exista deja una PENDING
    public CererePrietenie trimiteCerere(Long idFrom, Long idTo) {
        verificaExista(idFrom);
        verificaExista(idTo);
        if (idFrom.equals(idTo)) {
            throw new ServiceException("Nu iti poti trimite o cerere de prietenie tie insuti.");
        }
        if (prietenii.findOne(new Prietenie(idFrom, idTo).getId()) != null) {
            throw new ServiceException(nume(idFrom) + " si " + nume(idTo) + " sunt deja prieteni.");
        }
        boolean existaPending = !cereri.findAll(c ->
                c.getStatus() == StatusCerere.PENDING && c.esteIntre(idFrom, idTo)).isEmpty();
        if (existaPending) {
            throw new ServiceException("Exista deja o cerere in asteptare intre "
                    + nume(idFrom) + " si " + nume(idTo) + ".");
        }

        CererePrietenie cerere = new CererePrietenie(null, idFrom, idTo, StatusCerere.PENDING,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        if (cereri.save(cerere) != null) {
            throw new ServiceException("Cererea nu a putut fi salvata.");
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, cerere));
        return cerere;
    }

    public CererePrietenie raspundeCerere(Long idCerere, Long idUtilizator, boolean accepta) {
        CererePrietenie cerere = Optional.ofNullable(idCerere)
                .map(cereri::findOne)
                .orElseThrow(() -> new ServiceException("Nu exista cererea cu id-ul " + idCerere + "."));
        if (!cerere.getTo().equals(idUtilizator)) {
            throw new ServiceException("Doar destinatarul cererii poate raspunde la ea.");
        }
        if (cerere.getStatus() != StatusCerere.PENDING) {
            throw new ServiceException("Cererea a primit deja raspuns (" + cerere.getStatus() + ").");
        }

        // la APPROVED se salveaza prietenia
        if (accepta) {
            prietenii.save(new Prietenie(cerere.getFrom(), cerere.getTo()));
        }
        CererePrietenie raspunsa = cerere.cuStatus(accepta ? StatusCerere.APPROVED : StatusCerere.REJECTED);
        if (cereri.update(raspunsa) != null) {
            throw new ServiceException("Nu exista cererea cu id-ul " + idCerere + ".");
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, raspunsa));
        return raspunsa;
    }

    public List<CererePrietenie> getCereriPrimite(Long idUtilizator) {
        return cereri.findAll(c -> c.getTo().equals(idUtilizator)).stream()
                .sorted(Comparator.comparing(CererePrietenie::getDate).reversed()
                        .thenComparing(CererePrietenie::getId, Comparator.reverseOrder()))
                .toList();
    }

    private void verificaExista(Long id) {
        if (id == null || utilizatori.findOne(id) == null) {
            throw new ServiceException("Nu exista utilizator cu id-ul " + id + ".");
        }
    }

    private String nume(Long id) {
        return Optional.ofNullable(utilizatori.findOne(id))
                .map(u -> u.getPrenume() + " " + u.getNume())
                .orElse("#" + id);
    }
}