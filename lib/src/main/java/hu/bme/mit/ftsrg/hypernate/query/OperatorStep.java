package hu.bme.mit.ftsrg.hypernate.query;

/**
 * Abstract base class for fluent operator chaining in query builders.
 * Provides common comparison operators that work across all query implementations.
 * 
 * @param <B> the parent query builder type
 */
public abstract class OperatorStep<B extends IQuery<?>> {
    protected final String field;
    protected final B parent;

    /**
     * Creates an operator step for a given field.
     * 
     * @param field the field name to apply conditions to
     * @param parent the parent query builder
     */
    protected OperatorStep(String field, B parent) {
        this.field = field;
        this.parent = parent;
    }

    /**
     * Adds a condition to the query. Subclasses implement this to support different query types.
     * 
     * @param op the operator type
     * @param value the value to compare against
     * @return the parent query builder for chaining
     */
    protected abstract B addCondition(Operator op, Object value);

    /**
     * Adds an equality condition.
     * @param value the value to match
     * @return the parent query builder for chaining
     */
    public B equal(Object value) {
        return addCondition(Operator.EQUAL, value);
    }
    
    /**
     * Adds a greater-than condition.
     * @param value the value to compare against
     * @return the parent query builder for chaining
     */
    public B greaterThan(Object value) {
        return addCondition(Operator.GREATER_THAN, value);
    }
    
    /**
     * Adds a greater-than-or-equal condition.
     * @param value the value to compare against
     * @return the parent query builder for chaining
     */
    public B greaterThanEqual(Object value) {
        return addCondition(Operator.GREATER_THAN_EQUAL, value);
    }
    
    /**
     * Adds a less-than condition.
     * @param value the value to compare against
     * @return the parent query builder for chaining
     */
    public B lessThan(Object value) {
        return addCondition(Operator.LESS_THAN, value);
    }
    
    /**
     * Adds a less-than-or-equal condition.
     * @param value the value to compare against
     * @return the parent query builder for chaining
     */
    public B lessThanEqual(Object value) {
        return addCondition(Operator.LESS_THAN_EQUAL, value);
    }
    
    /**
     * Adds an inclusion condition (IN operator).
     * @param values the values to match against
     * @return the parent query builder for chaining
     */
    public B in(Object... values) {
        return addCondition(Operator.IN, values);
    }
    
    /**
     * Adds an existence check condition.
     * @param value true to check field exists, false otherwise
     * @return the parent query builder for chaining
     */
    public B exists(boolean value) {
        return addCondition(Operator.EQUAL, value);
    }
}
