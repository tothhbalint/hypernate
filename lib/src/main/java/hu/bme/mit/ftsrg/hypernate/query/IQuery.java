package hu.bme.mit.ftsrg.hypernate.query;

import java.util.List;

/**
 * Common interface for all query builders.
 * Defines the fluent API contract that both CouchDB and index-based queries implement,
 * allowing them to be used interchangeably.
 * 
 * @param <T> the entity type being queried
 */
interface IQuery<T> {

    /**
     * Starts a query condition on the specified field.
     * 
     * @param field the field name to query
     * @return an operator step for applying conditions
     */
    OperatorStep<? extends IQuery<T>> where(String field);

    /**
     * Adds an additional query condition (AND logic).
     * 
     * @param field the field name to query
     * @return an operator step for applying conditions
     */
    OperatorStep<? extends IQuery<T>> and(String field);

    /**
     * Specifies the sort order for query results.
     * 
     * @param field the field to sort by
     * @param order the sort direction
     * @return this query for chaining
     */
    IQuery<T> sortBy(String field, SortOrder order);

    /**
     * Limits the maximum number of results returned.
     * 
     * @param limit the maximum result count
     * @return this query for chaining
     */
    IQuery<T> limit(Integer limit);

    /**
     * Executes the query against the ledger.
     * 
     * @return a list of entities matching the query conditions
     */
    List<T> execute();
}
