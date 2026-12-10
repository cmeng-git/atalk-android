/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package net.java.sip.communicator.service.gui.internal;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;

/**
 * @author Lubomir Marinov
 * @author Yana Stamcheva
 */
public class GuiServiceActivator implements BundleActivator {
    /**
     * The <code>BundleContext</code> of the service.
     */
    private static BundleContext bundleContext;

    /**
     * Returns the <code>BundleContext</code>.
     *
     * @return bundle context
     */
    public static BundleContext getBundleContext() {
        return bundleContext;
    }

    /**
     * Initialize and start GUI service
     *
     * @param bundleContext the <code>BundleContext</code>
     */
    public void start(BundleContext bundleContext) {
        GuiServiceActivator.bundleContext = bundleContext;
    }

    /**
     * Stops this bundle.
     *
     * @param bundleContext the <code>BundleContext</code>
     */
    public void stop(BundleContext bundleContext) {
        if (GuiServiceActivator.bundleContext == bundleContext)
            GuiServiceActivator.bundleContext = null;
    }
}
