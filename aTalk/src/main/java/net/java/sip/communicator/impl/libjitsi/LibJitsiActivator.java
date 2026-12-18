package net.java.sip.communicator.impl.libjitsi;

import org.atalk.service.libjitsi.LibJitsi;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;

/**
 * @author Lyubomir Marinov
 * @author Eng Chong Meng
 */
public class LibJitsiActivator implements BundleActivator {
    public void start(BundleContext bundleContext)
            throws Exception {
        LibJitsi.start(bundleContext);
    }

    public void stop(BundleContext bundleContext)
            throws Exception {
    }
}
