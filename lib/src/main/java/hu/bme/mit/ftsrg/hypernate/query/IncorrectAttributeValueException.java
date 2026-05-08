package hu.bme.mit.ftsrg.hypernate.query;

import hu.bme.mit.ftsrg.hypernate.HypernateException;
import lombok.experimental.StandardException;

/**
 * Exception thrown when a query condition is applied with an incompatible value type for the field.
 */
@StandardException
public class IncorrectAttributeValueException extends HypernateException {}
