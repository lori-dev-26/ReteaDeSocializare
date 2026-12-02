package util.observer;

//interfata noua; service-urile sunt Observable
public interface Observable<E> {

    void addObserver(Observer<E> observer);
    void removeObserver(Observer<E> observer);
    void notifyObservers(E event);
}
