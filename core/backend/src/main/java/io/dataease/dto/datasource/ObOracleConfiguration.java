package io.dataease.dto.datasource;

import io.dataease.plugins.datasource.entity.JdbcConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

@Getter
@Setter
public class ObOracleConfiguration extends JdbcConfiguration {

    private String driver = "com.oceanbase.jdbc.Driver";
    private String extraParams = "";

    public String getUsername() {
        return StringUtils.trim(super.getUsername());
    }

    public String getJdbc() {
        String jdbc = "jdbc:oceanbase://HOSTNAME:PORT/DATABASE"
                .replace("HOSTNAME", StringUtils.trimToEmpty(getHost()))
                .replace("PORT", getPort().toString().trim())
                .replace("DATABASE", StringUtils.trimToEmpty(getDataBase()));
        if (StringUtils.isNotBlank(extraParams)) {
            jdbc = jdbc + "?" + extraParams.trim();
        }
        return jdbc;
    }

    public String getSchema() {
        if (StringUtils.isNotBlank(super.getSchema())) {
            return super.getSchema().trim();
        }
        String username = StringUtils.trimToEmpty(getUsername());
        if (StringUtils.isBlank(username)) {
            return "";
        }
        String account = username.split("[@#]", 2)[0];
        return account.toUpperCase(Locale.ROOT);
    }
}
