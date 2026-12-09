package grupo25.impltp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

//sacar exclude cuando se conecte la BD
@SpringBootApplication
public class ImplTpApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImplTpApplication.class, args);
    }

}

