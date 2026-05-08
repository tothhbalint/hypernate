# Design decisions

There are two entrypoints for the two different queries:
- ``find()`` handling Rich MangoDB Queries
- ``query()`` handling index based range queries using composite keys

Both queries share a common interface ``IQuery``. 
This interface defines the field specifiers ``where,and``.
To enable fluent API building, both use the `OperatorStep` abstract class, which provides common operator implementations like `equal`, `in`, and so on. Subclasses implement the `addCondition()` method specific to their builder.
Since certain conditions are specific to one query type or the other, each subclass extends this with its own capabilities, allowing query validation at compile time.
For example, negated conditions are disabled for indexed searches because negation can easily lead to full-table scans.

Currently complex queries including nested fields are not accounted for.
In the future they would look something like this: 
```java
registry.find()
        .where("FIELD")
        .equals("VALUE")
        .either(
                q -> q.where("OTHER_FIELD").equals("OTHER_VALUE")
                ...
)
```

To differentiate from normal `or` statements, it should use `either`/`neither` for grouping subqueries.
To achieve this, a different approach to building queries is required.
An Abstract Syntax Tree should be used, ideally implemented as an abstract class to replace the current `IQuery` interface.
This would enable both builder classes to share common logic for constructing a logic tree while allowing custom extraction logic specific to each builder type.

Runtime type safety is ensured through reflection-based validation. If `Lombok's FieldNameConstants` is used, field validation can also be performed at compile time.
Functions in `QueryUtil` use reflection to validate that the field exists and that the applied condition is compatible with the field's type.
These validation functions throw `QueryException` subclasses to signal incorrect query construction.

## CouchDB

For CouchDB, most rich query functionality is already implemented, except for field verification and more complex grouped queries.

## Index-Based Queries

To implement index-based queries, an index structure must first be supported.
The proposal is to create an `Index` type that stores the indexed entity type and the field on which the index is built.
These index entities are stored on the ledger with a key of the form:
```
idx~TYPE~INDEXED_FIELD~INDEX_VALUE
```
The stored data contains all the keys of the entities for which the index condition is true.
To support this, the `EntityUtil` class must be updated to handle index objects.

To execute queries using this index structure, the `getStateByRange()` function can be used to retrieve all matching keys.
Each key can then be extracted from the ledger and processed locally.

The relationship of the main classes:

```mermaid
---
title: Query Class Diagram


---
classDiagram
    direction BT
    
    class Registry {
        +find() RichQueryBuilder
        +query() RangeQueryBuilder
    }

    class IQuery {
        <<interface>>
        <<package-private>>
        +where(String) OperatorStep
        +and(String) OperatorStep
        +sortBy(String, SortOrder) IQuery
        +limit(Integer) IQuery
        +execute() List
        -addCondition(String, Operator, Object) void
    }

    class RichQueryBuilder {
        -QueryObject output
        +RichOperatorStep where(String)
        +RichOperatorStep and(String)
    }

    class RangeQueryBuilder {
        Index-based range queries
    }

    class OperatorStep {
        <<abstract>>
        #field String
        #parent B
        +equal(Object) B
        +greaterThan(Object) B
        +greaterThanEqual(Object) B
        +lessThan(Object) B
        +lessThanEqual(Object) B
        +in(Object...) B
        +exists(boolean) B
        #addCondition(Operator, Object)* B
    }

    class RichOperatorStep {
        +notEqual(Object) RichQueryBuilder
        +notIn(Object...) RichQueryBuilder
    }

    class RangeOperatorStep {
        No negation operators
    }


    class QueryUtil {
        +validateParams(Class, String, Object)$ void
        +processIterator(QueryResultsIterator, Class)$ List
    }
    
    RichQueryBuilder --|> IQuery : implements
    RangeQueryBuilder --|> IQuery : implements

    Registry --> RichQueryBuilder : creates
    Registry --> RangeQueryBuilder : creates
    
    RichQueryBuilder --> RichOperatorStep : creates
    RangeQueryBuilder --> RangeOperatorStep : creates
    
    RichOperatorStep --|> OperatorStep : extends
    RangeOperatorStep --|> OperatorStep : extends
    
    RichQueryBuilder --> QueryUtil : uses
    RangeQueryBuilder --> QueryUtil : uses
```