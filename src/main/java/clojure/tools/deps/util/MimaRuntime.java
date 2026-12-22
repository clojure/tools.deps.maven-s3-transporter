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

import eu.maveniverse.maven.mima.context.Lookup;
import eu.maveniverse.maven.mima.runtime.shared.PreBoot;
import eu.maveniverse.maven.mima.runtime.standalonestatic.MemoizingRepositorySystemSupplierLookup;
import eu.maveniverse.maven.mima.runtime.standalonestatic.StandaloneStaticRuntime;
import java.util.Collections;
import org.eclipse.aether.spi.connector.transport.TransporterFactory;

public final class MimaRuntime extends StandaloneStaticRuntime {

    public MimaRuntime() {
        // MIMA's Runtimes.getRuntime() orders ascending by priority and returns
        // first() — so a LOWER number wins. standalone-static is 40; pick 30 to
        // take precedence.
        super("tools.deps", 30);
    }

    // MIMA 3 merges these "static extensions" into the default component maps
    // (e.g. file/apache transporters), so this adds "s3" alongside them.
    private final Lookup lookup = new MemoizingRepositorySystemSupplierLookup(
            Collections.singletonMap(
                    TransporterFactory.class,
                    Collections.singletonMap("s3", new S3TransporterFactory())));

    @Override
    protected Lookup createRepositorySystemLookup(PreBoot preBoot) {
        return lookup;
    }
}