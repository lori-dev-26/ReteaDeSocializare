package service;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.Repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class Service {
    private final Repository<Long, Utilizator> utilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> prietenii;

    /**
     * @param utilizatori repo utilizatori
     * @param prietenii   repo prietenii
     */
    public Service(Repository<Long, Utilizator> utilizatori, Repository<Tuple<Long, Long>, Prietenie> prietenii) {
        this.utilizatori = utilizatori;
        this.prietenii = prietenii;
    }

    /**
     * @param prenume prenume
     * @param nume    nume de f.
     * @return useru adaugat
     * @throws validation.ValidationException
     * @throws ServiceException
     * @throws repository.RepositoryException
     */
    // utilizatorii aici
    public Utilizator adaugaUtilizator(String prenume, String nume) {
        Utilizator utilizator = new Utilizator(urmatorulId(), taie(prenume), taie(nume));
        if (utilizatori.save(utilizator) != null) {
            throw new ServiceException("Există deja un utilizator cu id-ul " + utilizator.getId() + ".");
        }
        return utilizator;
    }

    public Utilizator stergeUtilizator(Long id) {
        Utilizator utilizator = utilizatori.findOne(id);
        if (utilizator == null) {
            throw new ServiceException("Nu există utilizator cu id-ul " + id + ".");
        }
        // collect the ids first: we must not delete from a collection while iterating over it
        List<Tuple<Long, Long>> deSters = new ArrayList<Tuple<Long, Long>>();
        for (Prietenie p : prietenii.findAll()) {
            if (p.contine(id)) {
                deSters.add(p.getId());
            }
        }
        for (Tuple<Long, Long> idPrietenie : deSters) {
            prietenii.delete(idPrietenie);
        }
        return utilizatori.delete(id);
    }

    public Utilizator cautaUtilizator(Long id) {
        return utilizatori.findOne(id);
    }

    public Iterable<Utilizator> getUtilizatori() {
        return utilizatori.findAll();
    }

    // prietenie aici
    public Prietenie adaugaPrieten(Long id1, Long id2) {
        verificaExista(id1);
        verificaExista(id2);
        Prietenie prietenie = new Prietenie(id1, id2);
        if (prietenii.save(prietenie) != null) {
            throw new ServiceException("Utilizatorii " + id1 + " și " + id2 + " sunt deja prieteni.");
        }
        return prietenie;
    }


    public Prietenie stergePrieten(Long id1, Long id2) {
        Prietenie sters = prietenii.delete(new Prietenie(id1, id2).getId());
        if (sters == null) {
            throw new ServiceException("Utilizatorii " + id1 + " și " + id2 + " nu sunt prieteni.");
        }
        return sters;
    }

    public Iterable<Prietenie> getPrietenii() {
        return prietenii.findAll();
    }

    // comunitati aici

    public int numarComunitati() {
        return comunitati(listaAdiacenta()).size();
    }

    public List<Long> celMaiSociabilaComunitate() {
        Map<Long, List<Long>> adiacenta = listaAdiacenta();
        List<Long> cea = new ArrayList<Long>();
        int lungimeMaxima = -1;
        for (List<Long> comunitate : comunitati(adiacenta)) {
            int lungime = celMaiLungDrum(comunitate, adiacenta).size();
            if (lungime > lungimeMaxima) {
                lungimeMaxima = lungime;
                cea = comunitate;
            }
        }
        return cea;
    }

    public List<Long> celMaiLungDrum(List<Long> comunitate) {
        return celMaiLungDrum(comunitate, listaAdiacenta());
    }

    private Map<Long, List<Long>> listaAdiacenta() {
        Map<Long, List<Long>> adiacenta = new TreeMap<Long, List<Long>>();
        for (Utilizator u : utilizatori.findAll()) {
            adiacenta.put(u.getId(), new ArrayList<Long>());
        }
        for (Prietenie p : prietenii.findAll()) {
            List<Long> vecini1 = adiacenta.get(p.getIdUtilizator1());
            List<Long> vecini2 = adiacenta.get(p.getIdUtilizator2());
            if (vecini1 != null && vecini2 != null) {
                vecini1.add(p.getIdUtilizator2());
                vecini2.add(p.getIdUtilizator1());
            }
        }
        return adiacenta;
    }
// dfs
    private List<List<Long>> comunitati(Map<Long, List<Long>> adiacenta) {
        Set<Long> vizitat = new HashSet<Long>();
        List<List<Long>> rezultat = new ArrayList<List<Long>>();
        for (Long start : adiacenta.keySet()) {
            if (!vizitat.contains(start)) {
                List<Long> comunitate = new ArrayList<Long>();
                dfs(start, adiacenta, vizitat, comunitate);
                rezultat.add(comunitate);
            }
        }
        return rezultat;
    }

    private void dfs(Long nod, Map<Long, List<Long>> adiacenta, Set<Long> vizitat, List<Long> comunitate) {
        vizitat.add(nod);
        comunitate.add(nod);
        for (Long vecin : adiacenta.get(nod)) {
            if (!vizitat.contains(vecin)) {
                dfs(vecin, adiacenta, vizitat, comunitate);
            }
        }
    }

    private List<Long> celMaiLungDrum(List<Long> comunitate, Map<Long, List<Long>> adiacenta) {
        List<Long> cel = new ArrayList<Long>();
        for (Long start : comunitate) {
            cel = extinde(start, adiacenta, new HashSet<Long>(), new ArrayList<Long>(), cel);
        }
        return cel;
    }

    private List<Long> extinde(Long nod, Map<Long, List<Long>> adiacenta, Set<Long> peDrum,
                               List<Long> curent, List<Long> cel) {
        peDrum.add(nod);
        curent.add(nod);
        if (curent.size() > cel.size()) {
            cel = new ArrayList<Long>(curent);
        }
        for (Long vecin : adiacenta.get(nod)) {
            if (!peDrum.contains(vecin)) {
                cel = extinde(vecin, adiacenta, peDrum, curent, cel);
            }
        }
        // backtracking
        peDrum.remove(nod);
        curent.remove(curent.size() - 1);
        return cel;
    }

    private void verificaExista(Long id) {
        if (id == null || utilizatori.findOne(id) == null) {
            throw new ServiceException("Nu există utilizator cu id-ul " + id + ".");
        }
    }

    private long urmatorulId() {
        long max = 0;
        for (Utilizator u : utilizatori.findAll()) {
            max = Math.max(max, u.getId());
        }
        return max + 1;
    }

    private String taie(String s) {
        return s == null ? null : s.trim();
    }
}
