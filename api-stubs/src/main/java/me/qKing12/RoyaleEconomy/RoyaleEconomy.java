package me.qKing12.RoyaleEconomy;

import me.qKing12.RoyaleEconomy.API.APIHandler;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Compile-time stub of the RoyaleEconomy plugin class.
 *
 * <p>Exists only so the project compiles without a local
 * {@code libraries/RoyaleEconomy.jar} (the upstream project publishes no
 * Maven artifact). This class is never packaged into DeluxeBazaar.jar;
 * at runtime the real class is loaded from the RoyaleEconomy plugin
 * (softdepend). Signatures mirror upstream qKing12/RoyaleEconomy.
 */
public class RoyaleEconomy extends JavaPlugin {

    public static APIHandler apiHandler;

    public static APIHandler getApiHandler() {
        throw new UnsupportedOperationException("Compile-time stub only");
    }
}
