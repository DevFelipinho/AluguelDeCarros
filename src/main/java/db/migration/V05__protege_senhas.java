package db.migration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class V05__protege_senhas extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        Connection connection = context.getConnection();
        PasswordEncoder encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

        try (Statement consulta = connection.createStatement();
             ResultSet usuarios = consulta.executeQuery("select id, senha from usuario");
             PreparedStatement atualizacao = connection.prepareStatement("update usuario set senha = ? where id = ?")) {
            while (usuarios.next()) {
                String senha = usuarios.getString("senha");
                if (!senha.startsWith("{argon2}")) {
                    atualizacao.setString(1, "{argon2}" + encoder.encode(senha));
                    atualizacao.setLong(2, usuarios.getLong("id"));
                    atualizacao.executeUpdate();
                }
            }
        }
    }
}
