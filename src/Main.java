import apply.StaticDaleDB;
import refactor.StaticTreeMap;
import refactor.TreeMap;
import apply.DaleDB;

/**
 * Entry point exposing factory methods for the map implementations.
 *
 * @author Javier Chen
 * @version 1.0
 */
public class Main {

    /**
     * Creates and returns a new {@link StaticTreeMap} instance.
     *
     * @param <K> the type of keys; must implement {@link Comparable}
     * @param <V> the type of values
     * @return a new {@link StaticTreeMap} instance
     */
    public static <K extends Comparable<? super K>, V> StaticTreeMap<K, V> getTreeMapInstance() {
        return new TreeMap();
    }

    /**
     * Creates and returns a new {@link StaticDaleDB} instance.
     *
     * @return a new {@link StaticDaleDB} instance
     */
    public static StaticDaleDB getDaleDBInstance() {
        return new DaleDB();
    }
}