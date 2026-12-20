package karypov.dolotbek.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        // таблицы создаются, только если их ещё нет
        runScript("schema.sql");

        // тестовые данные загружаются только в пустую базу (первый запуск)
        Integer suppliers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM suppliers", Integer.class);
        if (suppliers == null || suppliers == 0) {
            runScript("data.sql");
        }
    }

    private void runScript(String name) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(name));
        populator.setSqlScriptEncoding("UTF-8");
        populator.execute(dataSource);
    }
}