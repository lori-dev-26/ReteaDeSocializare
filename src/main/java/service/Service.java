package service;

import domain.Entity;
import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.FriendsPagingRepository;
import repository.PagingRepository;
import repository.Repository;
import util.Colectii;
import util.events.ChangeEventType;
import util.events.EntityChangeEvent;
import util.observer.Observable;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;


//Service este Observable si anunta controllerele dupa fiecare modificare
public class Service implements Observable<EntityChangeEvent> {
    private final Repository<Long, Utilizator> utilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> prietenii;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    public Service(Repository<Long, Utilizator> utilizatori, Repository<Tuple<Long, Long>, Prietenie> prietenii) {
        this.utilizatori = utilizatori;
        this.prietenii = prietenii;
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

    public Utilizator adaugaUtilizator(String prenume, String nume) {
        Utilizator utilizator = new Utilizator(null, taie(prenume), taie(nume));
        if (utilizatori.save(utilizator) != null) {
            throw new ServiceException("Utilizatorul nu a putut fi adaugat.");
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, utilizator)); // Lab 7
        return utilizator; // id-ul a fost setat de repository la salvare
    }

    // modificarea unui utilizator, folosita de fereastra de editare
    public Utilizator modificaUtilizator(Long id, String prenume, String nume) {
        verificaExista(id);
        Utilizator utilizator = new Utilizator(id, taie(prenume), taie(nume));
        if (utilizatori.update(utilizator) != null) {
            throw new ServiceException("Nu exista utilizator cu id-ul " + id + ".");
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, utilizator));
        return utilizator;
    }

    // aici stream este sursa, map este intermediara
    // iar forEach este terminala

    public Utilizator stergeUtilizator(Long id) {
        cautaUtilizator(id).orElseThrow(() -> new ServiceException("Nu exista utilizator cu id-ul " + id + "."));

        prietenii.findAll(p -> p.contine(id)).stream()
                .map(Prietenie::getId)
                .forEach(prietenii::delete);
        Utilizator sters = utilizatori.delete(id);
        notifyObservers(new EntityChangeEvent(ChangeEventType.DELETE, sters)); // Lab 7
        return sters;
    }

    public Optional<Utilizator> cautaUtilizator(Long id) {
        return Optional.ofNullable(utilizatori.findOne(id));
    }

    public List<Utilizator> cautaUtilizatori(Predicate<Utilizator> criteriu) {
        return utilizatori.findAll(criteriu);
    }

    public List<Utilizator> getUtilizatori() {
        return Colectii.stream(utilizatori.findAll()).toList();
    }

    public boolean paginareDisponibila() {
        return utilizatori instanceof PagingRepository && prietenii instanceof FriendsPagingRepository;
    }

    public Page<Utilizator> getUtilizatoriPePagina(int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if (!(utilizatori instanceof PagingRepository<Long, Utilizator> paginat)) {
            throw new UnsupportedOperationException("paginarea merge doar cu repository.type=DATABASE");
        }
        return paginat.findAllOnPage(pageable);
    }

    public Page<Utilizator> getPrieteniPePagina(Long idUtilizator, int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if (!(prietenii instanceof FriendsPagingRepository paginat)) {
            throw new UnsupportedOperationException("paginarea merge doar cu repository.type=DATABASE");
        }
        verificaExista(idUtilizator);
        return paginat.findFriendsOnPage(idUtilizator, pageable);
    }

    public Prietenie adaugaPrieten(Long id1, Long id2) {
        verificaExista(id1);
        verificaExista(id2);
        Prietenie prietenie = new Prietenie(id1, id2);
        if (prietenii.save(prietenie) != null) {
            throw new ServiceException("Utilizatorii " + id1 + " si " + id2 + " sunt deja prieteni.");
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, prietenie)); // Lab 7
        return prietenie;
    }

    public Prietenie stergePrieten(Long id1, Long id2) {
        Prietenie stearsa = Optional.ofNullable(prietenii.delete(new Prietenie(id1, id2).getId()))
                .orElseThrow(() -> new ServiceException("Utilizatorii " + id1 + " si " + id2 + " nu sunt prieteni."));
        notifyObservers(new EntityChangeEvent(ChangeEventType.DELETE, stearsa)); // Lab 7
        return stearsa;
    }

    public List<Prietenie> getPrietenii() {
        return Colectii.stream(prietenii.findAll()).toList();
    }

    public long numarPrieteni(Utilizator utilizator) {
        return prietenii.findAll(p -> p.contine(utilizator.getId())).size();
    }

    public int numarComunitati() {
        return comunitati(listaAdiacenta()).size();
    }


    // transformat si aici din bucla in:

    public Optional<List<Long>> celMaiSociabilaComunitate() {
        Map<Long, List<Long>> adiacenta = listaAdiacenta();
        return comunitati(adiacenta).stream()
                .map(comunitate -> new Evaluata(comunitate, celMaiLungDrum(comunitate, adiacenta).size()))
                .max(Comparator.comparingInt(Evaluata::lungimeDrum))
                .map(Evaluata::membri);
    }

    public List<Long> celMaiLungDrum(List<Long> comunitate) {
        return celMaiLungDrum(comunitate, listaAdiacenta());
    }

    private record Evaluata(List<Long> membri, int lungimeDrum) {
    }

    private Map<Long, List<Long>> listaAdiacenta() {
        Set<Long> ids = Colectii.stream(utilizatori.findAll())
                .map(Entity::getId)
                .collect(Collectors.toSet());
        Map<Long, List<Long>> vecini = Colectii.stream(prietenii.findAll())
                .filter(p -> ids.contains(p.getIdUtilizator1()) && ids.contains(p.getIdUtilizator2()))
                .flatMap(p -> Stream.of(Tuple.of(p.getIdUtilizator1(), p.getIdUtilizator2()),
                        Tuple.of(p.getIdUtilizator2(), p.getIdUtilizator1())))
                .collect(Collectors.groupingBy(Tuple::getFirst,
                        Collectors.mapping(Tuple::getSecond, Collectors.toList())));
        return ids.stream().collect(Collectors.toMap(Function.identity(),
                id -> vecini.getOrDefault(id, List.of()), (a, b) -> a, TreeMap::new));
    }

    private List<List<Long>> comunitati(Map<Long, List<Long>> adiacenta) {
        return adiacenta.keySet().stream()
                .map(start -> dfs(start, adiacenta))
                .filter(componenta -> Collections.min(componenta).equals(componenta.get(0)))
                .toList();
    }

    private List<Long> dfs(Long start, Map<Long, List<Long>> adiacenta) {
        Set<Long> vizitat = new LinkedHashSet<>();
        viziteaza(start, adiacenta, vizitat);
        return new ArrayList<>(vizitat);
    }

    private void viziteaza(Long nod, Map<Long, List<Long>> adiacenta, Set<Long> vizitat) {
        vizitat.add(nod);
        adiacenta.get(nod).stream()
                .filter(vecin -> !vizitat.contains(vecin))
                .forEach(vecin -> viziteaza(vecin, adiacenta, vizitat));
    }

    private List<Long> celMaiLungDrum(List<Long> comunitate, Map<Long, List<Long>> adiacenta) {
        return comunitate.stream().reduce(List.<Long>of(),
                (cel, start) -> extinde(start, adiacenta, new HashSet<>(), new ArrayList<>(), cel),
                (a, b) -> a.size() >= b.size() ? a : b);
    }

    private List<Long> extinde(Long nod, Map<Long, List<Long>> adiacenta, Set<Long> peDrum,
                               List<Long> curent, List<Long> cel) {
        peDrum.add(nod);
        curent.add(nod);
        if (curent.size() > cel.size()) {
            cel = new ArrayList<>(curent);
        }
        for (Long vecin : adiacenta.get(nod)) {
            if (!peDrum.contains(vecin)) {
                cel = extinde(vecin, adiacenta, peDrum, curent, cel);
            }
        }
        peDrum.remove(nod);
        curent.remove(curent.size() - 1);
        return cel;
    }

    private void verificaExista(Long id) {
        Optional.ofNullable(id)
                .flatMap(this::cautaUtilizator)
                .orElseThrow(() -> new ServiceException("Nu exista utilizator cu id-ul " + id + "."));
    }

    private String taie(String s) {
        return Optional.ofNullable(s).map(String::trim).orElse(null);
    }
}
