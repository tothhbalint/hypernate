package hu.bme.mit.ftsrg.hypernate.query;

import lombok.Getter;

/**
 * Enumeration of comparison operators that can be used in queries.
 * Each operator is mapped to its CouchDB Mango query syntax equivalent.
 */
@Getter
public enum Operator {
    /** Equality comparison */
    EQUAL("$eq"),
    /** Not equal comparison */
    NOT_EQUAL("$neq"),
    /** Greater than comparison */
    GREATER_THAN("$gt"),
    /** Greater than or equal comparison */
    GREATER_THAN_EQUAL("$gte"),
    /** Less than comparison */
    LESS_THAN("$lt"),
    /** Less than or equal comparison */
    LESS_THAN_EQUAL("$lte"),
    /** Inclusion in a set of values */
    IN("$in"),
    /** Exclusion from a set of values */
    NOT_IN("$nin"),
    /** Field existence check */
    EXISTS("$exists");

    private final String mango;
    
    Operator(String mango) {
        this.mango = mango;
    }
}
