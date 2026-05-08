package hu.bme.mit.ftsrg.hypernate.query;

import org.hyperledger.fabric.shim.ChaincodeStub;
import org.hyperledger.fabric.shim.ledger.KeyValue;
import org.hyperledger.fabric.shim.ledger.QueryResultsIterator;

import java.util.*;

import static hu.bme.mit.ftsrg.hypernate.util.JSON.serialize;

/**
 * Rich query builder using CouchDB Mango JSON selector syntax.
 * Supports fluent API for building complex queries with conditions, sorting, and limiting.
 */
public class RichQueryBuilder<T> implements IQuery<T> {
    private final Class<T> clazz;
    private final ChaincodeStub stub;

    private final QueryObject output;

    /**
     * Creates a new rich query builder for CouchDB Mango queries.
     * 
     * @param clazz the entity class to query
     * @param stub the Hyperledger Fabric chaincode stub
     */
    public RichQueryBuilder(Class<T> clazz, ChaincodeStub stub) {
        this.clazz = clazz;
        this.stub = stub;
        this.output = new QueryObject();
    }

    /**
     * Internal helper class that builds the Mango query JSON structure.
     * Accumulates query conditions, sort specifications, and limit.
     */
    private static class QueryObject {
        private final Map<String, Map<String, Object>> selector = new LinkedHashMap<>();
        private final List<Map<String, String>> sort = new LinkedList<>();
        private Integer limit;

        /**
         * Adds a field condition to the selector.
         * Creates the field entry if it doesn't exist, then adds the operator/value pair.
         * 
         * @param field the field name
         * @param operator the comparison operator
         * @param value the value to compare against
         */
        void addCondition(String field, Operator operator, Object value) {
            if (!selector.containsKey(field)) {
                selector.put(field, new HashMap<>());
            }
            selector.get(field).put(operator.getMango(), value);
        }

        /**
         * Adds a sort specification.
         * 
         * @param field the field to sort by
         * @param order the sort order string ("asc" or "desc")
         */
        void addSort(String field, String order) {
            Map<String, String> sortEntry = new LinkedHashMap<>();
            sortEntry.put(field, order);
            sort.add(sortEntry);
        }

        /**
         * Sets the result limit.
         * 
         * @param limit the maximum number of results to return
         */
        void setLimit(Integer limit) {
            this.limit = limit;
        }

        /**
         * Builds the complete Mango query JSON structure.
         * 
         * @return the serialized JSON query string
         */
        String build() {
            Map<String, Object> query = new LinkedHashMap<>();
            query.put("selector", selector);
            if (!sort.isEmpty()) {
                query.put("sort", sort);
            }
            if (limit != null) {
                query.put("limit", limit);
            }
            return serialize(query);
        }
    }

    /**
     * Operator step implementation for CouchDB Mango queries.
     * Supports additional negation operators (notEqual, notIn) specific to CouchDB.
     */
    public class RichOperatorStep extends OperatorStep<RichQueryBuilder<T>> {
        /**
         * Creates an operator step for a field in rich queries.
         * 
         * @param field the field name
         * @param parent the parent rich query builder
         */
        public RichOperatorStep(String field, RichQueryBuilder<T> parent) {
            super(field, parent);
        }

        @Override
        protected RichQueryBuilder<T> addCondition(Operator op, Object value) {
            parent.addCondition(field, op, value);
            return parent;
        }

        /**
         * Adds a "not in" condition (CouchDB-specific).
         * Not supported in index-based queries.
         * 
         * @param values the values to exclude
         * @return the parent query builder for chaining
         */
        public RichQueryBuilder<T> notIn(Object... values) {
            return addCondition(Operator.NOT_IN, values);
        }

        /**
         * Adds a "not equal to" condition (CouchDB-specific).
         * Not supported in index-based queries.
         * 
         * @param value the value to exclude
         * @return the parent query builder for chaining
         */
        public RichQueryBuilder<T> notEqual(Object value) {
            return addCondition(Operator.NOT_EQUAL, value);
        }
    }

    /**
     * Starts a condition on the specified field.
     * 
     * @param field the field name
     * @return an operator step to apply conditions
     */
    @Override
    public RichOperatorStep where(String field) {
        return new RichOperatorStep(field, this);
    }

    /**
     * Adds a second condition on the specified field (AND logic).
     * 
     * @param field the field name
     * @return an operator step to apply conditions
     */
    @Override
    public RichOperatorStep and(String field) {
        return new RichOperatorStep(field, this);
    }

    /**
     * Adds sorting to the query results.
     * 
     * @param field the field to sort by
     * @param order the sort order (ASC or DESC)
     * @return this builder for chaining
     */
    @Override
    public RichQueryBuilder<T> sortBy(String field, SortOrder order) {
        output.addSort(field, order.getValue());
        return this;
    }

    /**
     * Limits the number of results returned.
     * 
     * @param limit the maximum number of results
     * @return this builder for chaining
     */
    @Override
    public RichQueryBuilder<T> limit(Integer limit) {
        output.setLimit(limit);
        return this;
    }

    /**
     * Executes the query and returns matching entities.
     * 
     * @return a list of entities matching the query conditions
     */
    @Override
    public List<T> execute() {
        String json_query = output.build();
        QueryResultsIterator<KeyValue> iterator = stub.getQueryResult(json_query);

        return QueryUtil.processIterator(iterator, clazz);
    }

    /**
     * Internal method for OperatorStep to add conditions.
     * Package-private - not part of public API.
     */
    private void addCondition(String field, Operator operator, Object value) {
        output.addCondition(field, operator, value);
    }
}
