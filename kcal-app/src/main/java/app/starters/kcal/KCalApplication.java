package app.starters.kcal;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class KCalApplication {

    public static void main(String... args) {
        Quarkus.run(args);
    }
}
