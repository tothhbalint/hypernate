package hu.bme.mit.ftsrg.hypernate;

import hu.bme.mit.ftsrg.hypernate.annotations.AttributeInfo;
import hu.bme.mit.ftsrg.hypernate.annotations.PrimaryKey;
import hu.bme.mit.ftsrg.hypernate.registry.Registry;
import hu.bme.mit.ftsrg.hypernate.query.*;
import lombok.experimental.FieldNameConstants;
import org.hyperledger.fabric.shim.ChaincodeStub;
import org.hyperledger.fabric.shim.ledger.QueryResultsIterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class QueryTest {
    @Mock
    private ChaincodeStub stub;

    private Registry registry;

    @BeforeEach
    void setup() {
        registry = new Registry(stub);
    }

    @FieldNameConstants
    @PrimaryKey(@AttributeInfo(name = Asset.Fields.assetID))
    public record Asset(
            String assetID,
            String color,
            int size,
            int appraisedValue,
            String owner) {
    }

    /**
     * Simple test verifying that the provided example code generates a correct couchDB query
     */
    @Test
    void execute_calls_stub_with_correct_json() {
        String expectedJson = "{\"selector\":{\"color\":{\"$eq\":\"blue\"},\"size\":{\"$gt\":10}},\"sort\":[{\"appraisedValue\":\"desc\"}],\"limit\":50}";
        
        when(stub.getQueryResult(expectedJson)).thenReturn(mock(QueryResultsIterator.class));

        registry.find(Asset.class)
                .where("color").equal("blue")
                .and("size").greaterThan(10)
                .sortBy("appraisedValue", SortOrder.DESC)
                .limit(50)
                .execute();

        verify(stub).getQueryResult(expectedJson);
    }
}
