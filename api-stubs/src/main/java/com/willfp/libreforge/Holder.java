package com.willfp.libreforge;

import com.willfp.libreforge.conditions.ConditionList;
import com.willfp.libreforge.effects.EffectList;
import org.bukkit.NamespacedKey;

/**
 * Compile-time stub of libreforge's Holder interface (libreforge 4.73.0,
 * the version EcoItems 5.59.2 was built against).
 *
 * <p>Why this exists: the {@code com.willfp:libreforge} artifact published
 * to the Auxilor Maven repository is an empty loader jar (2 entries, no
 * classes) - the real libreforge classes only ship inside the libreforge
 * plugin jar, which is not in any Maven repository. The old Maven build
 * used that plugin jar as a system-scoped dependency.
 *
 * <p>{@code EcoItem} (from EcoItems) implements this interface, so javac
 * needs the type on the compile classpath ("cannot access Holder"
 * otherwise). This stub is compileOnly and is never packaged into
 * DeluxeBazaar.jar; at runtime the real interface is provided by the
 * libreforge plugin that EcoItems already requires on the server.
 * No DeluxeBazaar source calls these methods - they only mirror the
 * upstream signatures (Kotlin {@code val id/effects/conditions}).
 */
public interface Holder {

    NamespacedKey getId();

    EffectList getEffects();

    ConditionList getConditions();
}
