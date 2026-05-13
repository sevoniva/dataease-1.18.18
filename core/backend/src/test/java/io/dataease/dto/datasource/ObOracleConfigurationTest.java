package io.dataease.dto.datasource;

import io.dataease.plugins.common.constants.DatasourceTypes;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ObOracleConfigurationTest {

    @Test
    public void datasourceTypesContainsOceanBaseOracle() {
        DatasourceTypes type = DatasourceTypes.valueOf("obOracle");

        assertEquals("obOracle", type.getType());
        assertEquals("OceanBase Oracle", type.getName());
        assertEquals("1,2,3,4,5", type.getSurpportVersions());
    }

    @Test
    public void getJdbcBuildsDirectObserverUrl() {
        ObOracleConfiguration configuration = new ObOracleConfiguration();
        configuration.setHost("127.0.0.1");
        configuration.setPort(2881);
        configuration.setDataBase("TEST");
        configuration.setUsername("test@obora");

        assertEquals("jdbc:oceanbase://127.0.0.1:2881/TEST", configuration.getJdbc());
        assertEquals("TEST", configuration.getSchema());
    }

    @Test
    public void getJdbcBuildsObProxyUrl() {
        ObOracleConfiguration configuration = new ObOracleConfiguration();
        configuration.setHost("127.0.0.1");
        configuration.setPort(2883);
        configuration.setDataBase("TEST");
        configuration.setUsername("test@obora#obdemo");

        assertEquals("jdbc:oceanbase://127.0.0.1:2883/TEST", configuration.getJdbc());
        assertEquals("TEST", configuration.getSchema());
    }

    @Test
    public void getJdbcAllowsEmptyDatabaseForCurrentSchemaConnections() {
        ObOracleConfiguration configuration = new ObOracleConfiguration();
        configuration.setHost("127.0.0.1");
        configuration.setPort(2881);
        configuration.setDataBase("");

        assertEquals("jdbc:oceanbase://127.0.0.1:2881/", configuration.getJdbc());
    }

    @Test
    public void getSchemaDefaultsToUppercaseUsernameBeforeTenantAndCluster() {
        ObOracleConfiguration configuration = new ObOracleConfiguration();
        configuration.setUsername("test@obora#obdemo");

        assertEquals("TEST", configuration.getSchema());
    }

    @Test
    public void getUsernameTrimsCopiedObProxyAccount() {
        ObOracleConfiguration configuration = new ObOracleConfiguration();
        configuration.setUsername(" test@obora#obdemo ");

        assertEquals("test@obora#obdemo", configuration.getUsername());
    }
}
