/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package org.atalk.impl.appupdate;

import net.java.sip.communicator.service.update.UpdateService;
import net.java.sip.communicator.util.SimpleServiceActivator;

import org.osgi.framework.BundleContext;

/**
 * Android update service activator.
 *
 * @author Pawel Domas
 * @author Eng Chong Meng
 */
public class UpdateActivator extends SimpleServiceActivator<UpdateService> {
    /**
     * <code>BundleContext</code> instance.
     */
    static BundleContext bundleContext;

    /**
     * Creates new instance of <code>UpdateActivator</code>.
     */
    public UpdateActivator() {
        super(UpdateService.class, "Android update service");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected UpdateService createServiceImpl() {
        return new UpdateServiceImpl();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void start(BundleContext bundleContext)
            throws Exception {
        UpdateActivator.bundleContext = bundleContext;
        super.start(bundleContext);
        ((UpdateServiceImpl) serviceImpl).removeOldDownloads();
    }
}
