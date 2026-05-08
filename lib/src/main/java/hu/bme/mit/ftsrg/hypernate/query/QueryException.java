package hu.bme.mit.ftsrg.hypernate.query;

import hu.bme.mit.ftsrg.hypernate.HypernateException;

/**
 * Base exception class for query-related errors.
 * Thrown when query construction or execution fails due to invalid field references or incompatible values.
 */
public class QueryException extends HypernateException { }
