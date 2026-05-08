package hu.bme.mit.ftsrg.hypernate.query;

import lombok.Getter;

/**
 * Enumeration of available sort orders for query results.
 */
@Getter
public enum SortOrder {
    /** Ascending order (A to Z, 0 to 9) */
    ASC("asc"),
    /** Descending order (Z to A, 9 to 0) */
    DESC("desc");

    private final String value;

    SortOrder(String value) {
        this.value = value;
    }
}
