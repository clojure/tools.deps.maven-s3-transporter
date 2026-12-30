/*
 * Copyright (c) Rich Hickey. All rights reserved.
 * The use and distribution terms for this software are covered by the
 * Eclipse Public License 1.0 (http://opensource.org/licenses/eclipse-1.0.php)
 * which can be found in the file epl-v10.html at the root of this distribution.
 * By using this software in any fashion, you are agreeing to be bound by
 * the terms of this license.
 * You must not remove this notice, or any other, from this software.
 */
package clojure.tools.deps.util;

import eu.maveniverse.maven.mima.context.Context;
import eu.maveniverse.maven.mima.context.ContextOverrides;
import eu.maveniverse.maven.mima.runtime.standalonestatic.StandaloneStaticRuntime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.aether.spi.connector.transport.TransporterFactory;

public final class MimaRuntime extends StandaloneStaticRuntime {

    public MimaRuntime() {
        // MIMA's Runtimes.getRuntime() orders ascending by priority and returns
        // first() — so a LOWER number wins. standalone-static is 40; pick 30 to
        // take precedence.
        super("tools.deps", 30);
    }

    @Override
    public Context create(ContextOverrides overrides) {
        // Add s3 static extension to default components
        Map<Class<?>, Map<String, Object>> ext = new HashMap<>(overrides.getStaticExtensions());
        Map<String, Object> tf = new HashMap<>(ext.getOrDefault(TransporterFactory.class, Collections.emptyMap()));
        tf.put("s3", new S3TransporterFactory());
        ext.put(TransporterFactory.class, tf);
        return super.create(overrides.toBuilder().withStaticExtensions(ext).build());
    }
}