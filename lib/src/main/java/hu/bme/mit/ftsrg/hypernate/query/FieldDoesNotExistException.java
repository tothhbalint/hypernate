package hu.bme.mit.ftsrg.hypernate.query;

import hu.bme.mit.ftsrg.hypernate.HypernateException;
import lombok.experimental.StandardException;

/**
 * Exception thrown when a query references a field that does not exist on the entity type.
 */
@StandardException
public class FieldDoesNotExistException extends HypernateException {}
