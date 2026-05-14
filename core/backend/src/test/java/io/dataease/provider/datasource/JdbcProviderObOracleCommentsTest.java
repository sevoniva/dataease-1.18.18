package io.dataease.provider.datasource;

import io.dataease.plugins.common.dto.datasource.TableField;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class JdbcProviderObOracleCommentsTest {

    @Test
    public void applyColumnCommentsUsesOracleDictionaryRemarks() {
        TableField id = field("ID", "ID");
        TableField name = field("USER_NAME", "USER_NAME");
        Map<String, String> comments = new HashMap<>();
        comments.put("ID", "主键ID");
        comments.put("USER_NAME", "用户名称");

        JdbcProvider.applyOracleColumnComments(java.util.Arrays.asList(id, name), comments);

        assertEquals("主键ID", id.getRemarks());
        assertEquals("用户名称", name.getRemarks());
    }

    @Test
    public void applyColumnCommentsKeepsFallbackNameWhenCommentIsBlank() {
        TableField amount = field("AMOUNT", "AMOUNT");
        Map<String, String> comments = new HashMap<>();
        comments.put("AMOUNT", " ");

        JdbcProvider.applyOracleColumnComments(java.util.Collections.singletonList(amount), comments);

        assertEquals("AMOUNT", amount.getRemarks());
    }

    private TableField field(String name, String remarks) {
        TableField field = new TableField();
        field.setFieldName(name);
        field.setRemarks(remarks);
        return field;
    }
}
