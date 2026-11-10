package repository.factory;

/**
 * Aici selectam tipul de repository si avem mai multe optiuni:
 * memory in memorie se sterge la fiecare repornire
 * file se pastreaza in fisier si cand repornim avem datele de dinainte
 * database urmeaza...
 */

public enum RepositoryType {
    MEMORY,

    FILE,

    DATABASE
}
