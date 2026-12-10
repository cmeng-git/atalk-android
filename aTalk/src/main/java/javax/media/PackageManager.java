/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 * 
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package javax.media;

import java.util.Vector;

/**
 * Standard JMF class -- see <a href=
 * "http://java.sun.com/products/java-media/jmf/2.1.1/apidocs/javax/media/PackageManager.html"
 * target="_blank">this class in the JMF Javadoc</a>.
 * <p>
 * Direct implementation delegating to {@link javax.media.pm.PackageManager} without reflection
 * to avoid {@link java.lang.reflect.InvocationTargetException} and performance/obfuscation issues.
 *
 * @author Ken Larson
 * @author Eng Chong Meng
 */
public class PackageManager {

    public static void commitContentPrefixList() {
        javax.media.pm.PackageManager.commitContentPrefixList();
    }

    public static void commitProtocolPrefixList() {
        javax.media.pm.PackageManager.commitProtocolPrefixList();
    }

    @SuppressWarnings("rawtypes")
    public static Vector getContentPrefixList() {
        return javax.media.pm.PackageManager.getContentPrefixList();
    }

    @SuppressWarnings("rawtypes")
    public static Vector getProtocolPrefixList() {
        return javax.media.pm.PackageManager.getProtocolPrefixList();
    }

    @SuppressWarnings("rawtypes")
    public static void setContentPrefixList(Vector list) {
        javax.media.pm.PackageManager.setContentPrefixList(list);
    }

    @SuppressWarnings("rawtypes")
    public static void setProtocolPrefixList(Vector list) {
        javax.media.pm.PackageManager.setProtocolPrefixList(list);
    }

    public PackageManager() {
    }
}
