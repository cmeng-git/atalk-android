/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package org.atalk.impl.configuration;

import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

import org.atalk.impl.timberlog.TimberLog;
import org.atalk.service.configuration.ConfigPropertyVetoException;
import org.atalk.service.configuration.ConfigVetoableChangeListener;
import org.atalk.service.configuration.ConfigurationService;

import org.jivesoftware.smack.util.StringUtils;

import timber.log.Timber;

/**
 * A straightforward implementation of the <code>ConfigurationService</code> using an XML or a
 * .properties file for storing properties. Currently only <code>String</code> properties are
 * meaningfully saved (we should probably consider how and whether we should take care of the rest).
 *
 * @author Emil Ivov
 * @author Damian Minkov
 * @author Lyubomir Marinov
 * @author Dmitri Melnikov
 * @author Pawel Domas
 * @author Eng Chong Meng
 */
public class ConfigurationServiceImpl implements ConfigurationService {
    /**
     * The name of the <code>ConfigurationStore</code> class to be used as the default when no
     * specific <code>ConfigurationStore</code> class is determined as necessary.
     */
    private static final String DEFAULT_CONFIGURATION_STORE_CLASS_NAME = "org.atalk.impl.configuration.SQLiteConfigurationStore";

    /**
     * Name of the file containing aTalk default properties.
     */
    private static final String DEFAULT_PROPS_FILE_NAME = "resources/atalk-defaults.properties";

    /**
     * A set of immutable properties deployed with the application during install time. The
     * properties in this file will be impossible to override and attempts to do so will simply be ignored.
     *
     * @see #defaultProperties
     */
    private final Map<String, String> immutableDefaultProperties = new HashMap<>();

    /**
     * A set of properties deployed with the application during install time. Contrary to the
     * properties in {@link #immutableDefaultProperties} the ones in this map can be overridden
     * with call to the <code>setProperty()</code> methods. Still, re-setting one of these properties
     * to <code>null</code> would cause for its initial value to be restored.
     */
    private final Map<String, String> defaultProperties = new HashMap<>();

    /**
     * Our event dispatcher.
     */
    private final ChangeEventDispatcher changeEventDispatcher = new ChangeEventDispatcher(this);

    /**
     * The {@code ConfigurationStore} implementation which contains the property name-value
     * associations of this {@code ConfigurationService} and performs their actual storing.
     */
    private ConfigurationStore store;

    public ConfigurationServiceImpl() {
        /*
         * XXX We explicitly delay the query for the FileAccessService implementation because
         * FileAccessServiceImpl looks for properties set by methods of ConfigurationServiceImpl.
         * We want to make sure that we have given the  chance to this ConfigurationServiceImpl
         * to set these properties before FileAccessServiceImpl looks for them.
         */

        try {
            debugPrintSystemProperties();
            loadDefaultProperties();
            reloadConfiguration();
        }
        catch (IOException ex) {
            Timber.e(ex, "Failed to load the configuration file");
        }
    }

    /**
     * Sets the property with the specified name to the specified value. Calling this method would
     * first trigger a PropertyChangeEvent that will be dispatched to all VetoableChangeListeners.
     * In case no complaints (PropertyVetoException) have been received, the property  will be
     * actually changed and a PropertyChangeEvent will be dispatched.
     *
     * @param propertyName the name of the property
     * @param property the object that we'd like to be come the new value of the property.
     *
     * @throws ConfigPropertyVetoException in case someone is not happy with the change.
     */
    @Override
    public void setProperty(String propertyName, Object property)
            throws ConfigPropertyVetoException {
        setProperty(propertyName, property, false);
    }

    /**
     * Sets the property of the specified name to the specified property. Calling this method would
     * first trigger a PropertyChangeEvent that will be dispatched to all VetoableChangeListeners.
     * In case no complaints (PropertyVetoException) have been received, the property will be
     * actually changed and a PropertyChangeEvent will be dispatched. This method also allows the
     * caller to specify whether the specified property is a system one.
     *
     * @param propertyName the name of the property to change.
     * @param property the new value of the specified property.
     * @param isSystem specifies whether the property being is a System property and should be
     * resolved against the system property set. If the property has previously been
     * specified as system then this value is internally forced to true.
     *
     * @throws ConfigPropertyVetoException in case someone is not happy with the change.
     */
    @Override
    public void setProperty(String propertyName, Object property, boolean isSystem)
            throws ConfigPropertyVetoException {
        Object oldValue = getProperty(propertyName);

        // first check whether the change is ok with everyone
        if (changeEventDispatcher.hasVetoableChangeListeners(propertyName))
            changeEventDispatcher.fireVetoableChange(propertyName, oldValue, property);

        // no exception was thrown - lets change the property and fire a change event
        // cmeng - define the location where to store the change properties - can be removed??? file system not use
        doSetProperty(propertyName, property, isSystem);
        try {
            storeConfiguration();
        }
        catch (IOException ex) {
            Timber.e("Failed to store configuration after a property change");
        }

        if (changeEventDispatcher.hasPropertyChangeListeners(propertyName))
            changeEventDispatcher.firePropertyChange(propertyName, oldValue, property);
    }

    /*
     * Implements ConfigurationService#setProperties(Map). Optimizes the setting of properties by
     * performing a single saving of the property store to the configuration file which is known
     * to be slow because it involves converting the whole store to a string representation
     * and writing a file to the disk.
     */
    @Override
    public void setProperties(Map<String, Object> properties)
            throws ConfigPropertyVetoException {
        // first check whether the changes are ok with everyone
        Map<String, Object> oldValues = new HashMap<>(properties.size());
        for (Map.Entry<String, Object> property : properties.entrySet()) {
            String propertyName = property.getKey();
            Object oldValue = getProperty(propertyName);

            oldValues.put(propertyName, oldValue);
            if (changeEventDispatcher.hasVetoableChangeListeners(propertyName))
                changeEventDispatcher.fireVetoableChange(propertyName, oldValue, property.getValue());
        }

        for (Map.Entry<String, Object> property : properties.entrySet())
            doSetProperty(property.getKey(), property.getValue(), false);

        try {
            storeConfiguration();
        }
        catch (IOException ex) {
            Timber.e("Failed to store configuration after property changes");
        }

        for (Map.Entry<String, Object> property : properties.entrySet()) {
            String propertyName = property.getKey();

            if (changeEventDispatcher.hasPropertyChangeListeners(propertyName))
                changeEventDispatcher.firePropertyChange(propertyName, oldValues.get(propertyName), property.getValue());
        }
    }

    /**
     * Performs the actual setting of a property with a specific name to a specific new value
     * without asking {@code VetoableChangeListener}, storing into the configuration file
     * and notifying {@code PropertyChangeListener}s.
     *
     * @param propertyName the name of the property which is to be set to a specific value
     * @param property the value to be assigned to the property with the specified name
     * @param isSystem <code>true</code> if the property with the specified name is to be set as a system
     * property; <code>false</code>, otherwise
     */
    private void doSetProperty(String propertyName, Object property, boolean isSystem) {
        // once set system, a property remains system even if the user specified something else
        if (isSystemProperty(propertyName))
            isSystem = true;

        // ignore requests to override immutable properties:
        if (immutableDefaultProperties.containsKey(propertyName))
            return;

        if (property == null) {
            store.removeProperty(propertyName);

            if (isSystem) {
                // we can't remove or null set a sys property so let's "empty" it.
                System.setProperty(propertyName, "");
            }
        }
        else if (isSystem) {
            // in case this is a system property, we must only store it in the System property set
            // and keep only a ref locally.
            System.setProperty(propertyName, property.toString());
            store.setSystemProperty(propertyName);
        }
        else {
            store.setNonSystemProperty(propertyName, property);
        }
    }

    /**
     * Removes the property with the specified name. Calling this method would first trigger a
     * PropertyChangeEvent that will be dispatched to all VetoableChangeListeners. In case no
     * complaints (PropertyVetoException) have been received, the property will be actually
     * changed and a PropertyChangeEvent will be dispatched. All properties with prefix
     * propertyName will also be removed.
     *
     * @param propertyName the name of the property to change.
     */
    @Override
    public int removeProperty(String propertyName) {
        List<String> childPropertyNames = getPropertyNamesByPrefix(propertyName, false);
        int size = childPropertyNames.size() + 1;
        // remove all child properties
        for (String pName : childPropertyNames) {
            removePropertyInternal(pName);
        }
        // remove the parent properties if any
        removePropertyInternal(propertyName);

        try {
            storeConfiguration();
        }
        catch (IOException ex) {
            Timber.e("Failed to store configuration after a property change");
        }
        return size;
    }

    /**
     * Removes the property with the specified name. Calling this method would first trigger a
     * PropertyChangeEvent that will be dispatched to all VetoableChangeListeners. In case no
     * complaints (PropertyVetoException) have been received, the property will be actually
     * changed and a PropertyChangeEvent will be dispatched. All properties with prefix
     * propertyName will also be removed.
     * Does not store anything.
     *
     * @param propertyName the name of the property to change.
     */
    private void removePropertyInternal(String propertyName) {
        Object oldValue = getProperty(propertyName);
        // first check whether the change is ok with everyone
        if (changeEventDispatcher.hasVetoableChangeListeners(propertyName))
            changeEventDispatcher.fireVetoableChange(propertyName, oldValue, null);

        // no exception was thrown - lets change the property and fire a change event
        Timber.log(TimberLog.FINER, "Will remove prop: %s", propertyName);

        store.removeProperty(propertyName);
        if (changeEventDispatcher.hasPropertyChangeListeners(propertyName))
            changeEventDispatcher.firePropertyChange(propertyName, oldValue, null);
    }

    /**
     * Returns the value of the property with the specified name or null if no such property exists.
     *
     * @param propertyName the name of the property that is being queried.
     *
     * @return the value of the property with the specified name.
     */
    @Override
    public Object getProperty(String propertyName) {
        Object result = immutableDefaultProperties.get(propertyName);
        if (result != null)
            return result;

        result = store.getProperty(propertyName);
        if (result == null)
            result = defaultProperties.get(propertyName);

        // cmeng - will enable for more testing later
//		if (result == null)
//			Timber.w("Found empty or null property value for: %s", propertyName);

        return result;
    }

    /**
     * Returns a <code>java.util.List</code> of <code>String</code>s containing all property names.
     *
     * @return a <code>java.util.List</code>containing all property names
     */
    @Override
    public List<String> getAllPropertyNames(String name) {
        List<String> resultKeySet = new LinkedList<>();
        Collections.addAll(resultKeySet, store.getPropertyNames(name));
        return resultKeySet;
    }

    /**
     * Returns a <code>java.util.List</code> of <code>String</code>s containing the all property names
     * that have the specified prefix. Depending on the value of the <code>exactPrefixMatch</code>
     * parameter the method will (when false) or will not (when exactPrefixMatch is true) include
     * property names that have prefixes longer than the specified <code>prefix</code> param.
     * <p>
     * Example:
     * Imagine a configuration service instance containing 2 properties only:<br>
     * <code>
     * net.java.sip.communicator.PROP1=value1<br>
     * net.java.sip.communicator.service.protocol.PROP1=value2
     * </code>
     * <p>
     * A call to this method with a prefix="net.java.sip.communicator" and exactPrefixMatch=true
     * would only return the first property - net.java.sip.communicator.PROP1, whereas the same
     * call with exactPrefixMatch=false would return both properties as the second prefix
     * includes the requested prefix string.
     * <p>
     * In addition to stored properties this method will also search the default mutable and
     * immutable properties.
     *
     * @param prefix a String containing the prefix (the non dotted non-caps part of a property name) that
     * we're looking for.
     * @param exactPrefixMatch a boolean indicating whether the returned property names should all have
     * a prefix that is an exact match of the the <code>prefix</code> param or whether properties with
     * prefixes that contain it but are longer than it are also accepted.
     *
     * @return a <code>java.util.List</code>containing all property name String-s matching the
     * specified conditions.
     */
    @Override
    public List<String> getPropertyNamesByPrefix(String prefix, boolean exactPrefixMatch) {
        HashSet<String> resultKeySet = new HashSet<>();

        // first fill in the names from the immutable default property set
        Set<String> propertyNameSet;
        String[] namesArray;

        if (!immutableDefaultProperties.isEmpty()) {
            propertyNameSet = immutableDefaultProperties.keySet();
            namesArray = propertyNameSet.toArray(new String[0]);
            getPropertyNamesByPrefix(prefix, exactPrefixMatch, namesArray, resultKeySet);
        }

        // now get property names from the current store.
        getPropertyNamesByPrefix(prefix, exactPrefixMatch, store.getPropertyNames(prefix), resultKeySet);

        // finally, get property names from mutable default property set.
        if (!defaultProperties.isEmpty()) {
            propertyNameSet = defaultProperties.keySet();
            namesArray = propertyNameSet.toArray(new String[0]);
            getPropertyNamesByPrefix(prefix, exactPrefixMatch, namesArray, resultKeySet);
        }
        return new ArrayList<>(resultKeySet);
    }

    /**
     * Updates the specified <code>String</code> <code>resultSet</code> to contain all property names in
     * the <code>names</code> array that partially or completely match the specified prefix.
     * Depending on the value of the <code>exactPrefixMatch</code> parameter the method will (when
     * false) or will not (when exactPrefixMatch is true) include property names that have prefixes
     * longer than the specified <code>prefix</code> param.
     *
     * @param prefix a String containing the prefix (the non dotted non-caps part of a property name) that
     * we're looking for.
     * @param exactPrefixMatch a boolean indicating whether the returned property names should all have
     * a prefix that is an exact match of the the <code>prefix</code> param or whether properties with
     * prefixes that contain it but are longer than it are also accepted.
     * @param names the list of names that we'd like to search.
     *
     * @return a reference to the updated result set.
     */
    private Set<String> getPropertyNamesByPrefix(String prefix, boolean exactPrefixMatch,
            String[] names, Set<String> resultSet) {
        for (String key : names) {
            // cmeng - A valid Property item must have a "." with suffix propertyName string
            int ix = key.lastIndexOf('.');
            if (ix != -1) {
                String keyPrefix = key.substring(0, ix);
                if (exactPrefixMatch) {
                    if (prefix.equals(keyPrefix)) {
                        resultSet.add(key);
                    }
                }
                else if (keyPrefix.startsWith(prefix)) {
                    resultSet.add(key);
                }
            }
        }
        return resultSet;
    }

    /**
     * Returns a <code>List</code> of <code>String</code>s containing the property names that have the
     * specified suffix. A suffix is considered to be everything after the last dot in the property name.
     * For example, imagine a configuration service instance containing two properties only:
     * {@code
     * net.java.sip.communicator.PROP1=value1
     * net.java.sip.communicator.service.protocol.PROP1=value2
     *
     * A call to this method with <code>suffix</code> equal to "PROP1" will return both properties,
     * whereas the call with <code>suffix</code> equal to "communicator.PROP1" or "PROP2" will return
     * an empty <code>List</code>. Thus, if the <code>suffix</code> argument contains a dot, nothing will be found.
     *
     * @param suffix the suffix for the property names to be returned
     *
     * @return a <code>List</code> of <code>String</code>s containing the property names which contain the
     * specified <code>suffix</code>
     */
    @Override
    public List<String> getPropertyNamesBySuffix(String suffix) {
        List<String> resultKeySet = new LinkedList<>();

        for (String key : store.getPropertyNames(suffix)) {
            int ix = key.lastIndexOf('.');

            if ((ix != -1) && suffix.equals(key.substring(ix + 1)))
                resultKeySet.add(key);
        }
        return resultKeySet;
    }

    /**
     * Adds a PropertyChangeListener to the listener list.
     *
     * @param listener the PropertyChangeListener to be added
     */
    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changeEventDispatcher.addPropertyChangeListener(listener);
    }

    /**
     * Removes a PropertyChangeListener from the listener list.
     *
     * @param listener the PropertyChangeListener to be removed
     */
    @Override
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        changeEventDispatcher.removePropertyChangeListener(listener);
    }

    /**
     * Adds a PropertyChangeListener to the listener list for a specific property.
     *
     * @param propertyName one of the property names listed above
     * @param listener the PropertyChangeListener to be added
     */
    @Override
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        changeEventDispatcher.addPropertyChangeListener(propertyName, listener);
    }

    /**
     * Removes a PropertyChangeListener from the listener list for a specific property.
     *
     * @param propertyName a valid property name
     * @param listener the PropertyChangeListener to be removed
     */
    @Override
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        changeEventDispatcher.removePropertyChangeListener(propertyName, listener);
    }

    /**
     * Adds a VetoableChangeListener to the listener list.
     *
     * @param listener the VetoableChangeListener to be added
     */
    @Override
    public void addVetoableChangeListener(ConfigVetoableChangeListener listener) {
        changeEventDispatcher.addVetoableChangeListener(listener);
    }

    /**
     * Removes a VetoableChangeListener from the listener list.
     *
     * @param listener the VetoableChangeListener to be removed
     */
    @Override
    public void removeVetoableChangeListener(ConfigVetoableChangeListener listener) {
        changeEventDispatcher.removeVetoableChangeListener(listener);
    }

    /**
     * Adds a VetoableChangeListener to the listener list for a specific property.
     *
     * @param propertyName one of the property names listed above
     * @param listener the VetoableChangeListener to be added
     */
    @Override
    public void addVetoableChangeListener(String propertyName, ConfigVetoableChangeListener listener) {
        changeEventDispatcher.addVetoableChangeListener(propertyName, listener);
    }

    /**
     * Removes a VetoableChangeListener from the listener list for a specific property.
     *
     * @param propertyName a valid property name
     * @param listener the VetoableChangeListener to be removed
     */
    @Override
    public void removeVetoableChangeListener(String propertyName, ConfigVetoableChangeListener listener) {
        changeEventDispatcher.removeVetoableChangeListener(propertyName, listener);
    }

    /*
     * Implements ConfigurationService#reloadConfiguration().
     */
    @Override
    public void reloadConfiguration()
            throws IOException {
        initConfiguration();
        store.reloadConfiguration(null);
    }

    /*
     * Implements ConfigurationService#storeConfiguration().
     */
    @Override
    public synchronized void storeConfiguration()
            throws IOException {
    }

    /**
     * Use with caution! Returns the name of the configuration file currently used. Placed in
     * HomeDirLocation/HomeDirName {@link #getScHomeDirLocation()} {@link #getScHomeDirName()}
     *
     * @return the name of the configuration file currently used.
     */
    @Override
    public String getConfigurationFilename() {
        return null;
    }

    @Override
    public boolean isBlindTrustBeforeVerification() {
        return getBoolean(PNAME_OMEMO_KEY_BLIND_TRUST, true);
    }

    /**
     * Returns the configuration file currently used by the implementation. If there is no such
     * file or this is the first time we reference it a new one is created.
     */
    private void initConfiguration() {
        Class<? extends ConfigurationStore> defaultConfigurationStoreClass = getDefaultConfigurationStoreClass();
        setConfigurationStore(defaultConfigurationStoreClass);

        /*
         * Make sure that the properties SC_HOME_DIR_LOCATION and SC_HOME_DIR_NAME are
         * available in the store of this instance so that users don't have to ask the system
         * properties again.
         */
        getScHomeDirLocation();
        getScHomeDirName();
    }

    /**
     * Returns the location of the directory where SIP Communicator is to store user specific data such as
     * configuration files. Message and call history as well as is bundle repository are store SQL Database.
     *
     * @return the location of the directory where SIP Communicator is to store user specific data
     * such as configuration files, message and call history as well as is bundle repository.
     */
    @Override
    public String getScHomeDirLocation() {
        // first let's check whether we already have the name of the directory set as a configuration property
        String scHomeDirLocation = null;
        if (store != null)
            scHomeDirLocation = getString(PNAME_SC_HOME_DIR_LOCATION);

        if (scHomeDirLocation == null) {
            // no luck, check whether user has specified a custom name in the system properties
            // return "/data/user/0/org.atalk.android/files" linked to /data/data/..
            scHomeDirLocation = getSystemProperty(PNAME_SC_HOME_DIR_LOCATION);

            if (scHomeDirLocation == null)
                scHomeDirLocation = getSystemProperty("user.home");

            // now save all this as a configuration property so that we don't have to look for it
            // in the sys props next time and so that it is available for other bundles to consult.
            if (store != null) {
                store.setNonSystemProperty(PNAME_SC_HOME_DIR_LOCATION, scHomeDirLocation);
            }
        }
        return scHomeDirLocation;
    }

    /**
     * Returns the name of the directory where SIP Communicator is to store user specific data
     * such as configuration files, message and call history as well as is bundle repository.
     *
     * @return the name of the directory where SIP Communicator is to store user specific data
     * such as configuration files, message and call history as well as is bundle repository.
     */
    @Override
    public String getScHomeDirName() {
        // first let's check whether we already have the name of the directory set as a configuration property
        String scHomeDirName = null;

        if (store != null)
            scHomeDirName = getString(PNAME_SC_HOME_DIR_NAME);

        if (scHomeDirName == null) {
            // no luck, check whether user has specified a custom name in the system properties
            // return "/data/user/0/org.atalk.android/files" linked to /data/data/..
            scHomeDirName = getSystemProperty(PNAME_SC_HOME_DIR_NAME);

            if (scHomeDirName == null)
                scHomeDirName = ".sip-communicator";

            // now save all this as a configuration property so that we don't have to look for it
            // in the sys props next time and so that it is available for other bundles to consult.
            if (store != null)
                store.setNonSystemProperty(PNAME_SC_HOME_DIR_NAME, scHomeDirName);
        }
        return scHomeDirName;
    }

    /**
     * Gets the <code>ConfigurationStore</code> <code>Class</code> to be used as the default when no
     * specific <code>ConfigurationStore</code> <code>Class</code> is determined as necessary.
     *
     * @return the <code>ConfigurationStore</code> <code>Class</code> to be used as the default when no
     * specific <code>ConfigurationStore</code> <code>Class</code> is determined as necessary
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends ConfigurationStore> getDefaultConfigurationStoreClass() {
        Class<? extends ConfigurationStore> defaultConfigurationStoreClass = null;

        Class<?> clazz = null;
        try {
            clazz = Class.forName(DEFAULT_CONFIGURATION_STORE_CLASS_NAME);
        }
        catch (ClassNotFoundException ignore) {
        }

        if ((clazz != null) && ConfigurationStore.class.isAssignableFrom(clazz))
            defaultConfigurationStoreClass = (Class<? extends ConfigurationStore>) clazz;
        return defaultConfigurationStoreClass;
    }

    /**
     * Returns the value of the specified java system property. In case the value was a zero
     * length String or one that only contained whitespaces, null is returned. This method is for
     * internal use only. Users of the configuration service are to use the getProperty() or
     * getString() methods which would automatically determine whether a property is system or not.
     *
     * @param propertyName the name of the property whose value we need.
     *
     * @return the value of the property with name propertyName or null if the value had length 0
     * or only contained spaces tabs or new lines.
     */
    private static String getSystemProperty(String propertyName) {
        String retval = System.getProperty(propertyName);
        return StringUtils.returnIfNotEmptyTrimmed(retval);
    }

    /**
     * Returns the String value of the specified property (minus all encompassing whitespaces)and
     * null in case no property value was mapped against the specified propertyName, or in case
     * the returned property string had zero length or contained whitespaces only.
     *
     * @param propertyName the name of the property that is being queried.
     *
     * @return the result of calling the property's toString method and null in case there was no
     * value mapped against the specified <code>propertyName</code>, or the returned string had zero
     * length or contained whitespaces only.
     */
    @Override
    public String getString(String propertyName) {
        Object propValue = getProperty(propertyName);
        if (propValue == null)
            return null;

        return StringUtils.returnIfNotEmptyTrimmed(propValue.toString());
    }

    /**
     * Returns the String value of the specified property and null in case no property value was
     * mapped against the specified propertyName, or in case the returned property string had
     * zero length or contained whitespaces only.
     *
     * @param propertyName the name of the property that is being queried.
     * @param defaultValue the value to be returned if the specified property name is not associated with a value
     * in this {@code ConfigurationService}
     *
     * @return the result of calling the property's toString method and {@code defaultValue}
     * in case there was no value mapped against the specified <code>propertyName</code>, or the
     * returned string had zero length or contained whitespaces only.
     */
    @Override
    public String getString(String propertyName, String defaultValue) {
        String value = getString(propertyName);
        return StringUtils.isNullOrEmpty(value) ? defaultValue : value;
    }

    /**
     * Implements ConfigurationService#getBoolean(String, boolean).
     */
    @Override
    public boolean getBoolean(String propertyName, boolean defaultValue) {
        String value = getString(propertyName);
        return StringUtils.isNullOrEmpty(value) ? defaultValue : Boolean.parseBoolean(value);
    }

    /**
     * Gets the value of a specific property as a signed decimal integer. If the specified
     * property name is associated with a value in this <code>ConfigurationService</code>, the string
     * representation of the value is parsed into a signed decimal integer according to the rules
     * of {@link Integer#parseInt(String)} . If parsing the value as a signed decimal integer
     * fails or there is no value associated with the specified property name,
     * <code>defaultValue</code> is returned.
     *
     * @param propertyName the name of the property to get the value of as a signed decimal integer
     * @param defaultValue the value to be returned if parsing the value of the specified property name as a
     * signed decimal integer fails or there is no value associated with the specified
     * property name in this <code>ConfigurationService</code>
     *
     * @return the value of the property with the specified name in this
     * <code>ConfigurationService</code> as a signed decimal integer; <code>defaultValue</code> if
     * parsing the value of the specified property name fails or no value is associated in this
     * <code>ConfigurationService</code> with the specified property name
     */
    @Override
    public int getInt(String propertyName, int defaultValue) {
        String stringValue = getString(propertyName);
        int intValue = defaultValue;

        if ((stringValue != null) && (!stringValue.isEmpty())) {
            try {
                intValue = Integer.parseInt(stringValue);
            }
            catch (NumberFormatException ex) {
                Timber.e(ex, " %sdoes not appear to be an integer. Defaulting to %s",
                        propertyName, defaultValue);
            }
        }
        return intValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getDouble(String propertyName, double defaultValue) {
        String stringValue = getString(propertyName);
        double doubleValue = defaultValue;

        if ((stringValue != null) && (!stringValue.isEmpty())) {
            try {
                doubleValue = Double.parseDouble(stringValue);
            }
            catch (NumberFormatException ex) {
                Timber.e(ex, "%s does not appear to be a double. Defaulting to %s",
                        propertyName, defaultValue);
            }
        }
        return doubleValue;
    }

    /**
     * Gets the value of a specific property as a signed decimal long integer. If the specified
     * property name is associated with a value in this <code>ConfigurationService</code>, the string
     * representation of the value is parsed into a signed decimal long integer according to
     * the rules of {@link Long#parseLong(String)} . If parsing the value as a signed decimal long
     * integer fails or there is no value associated with the specified property name,
     * <code>defaultValue</code> is returned.
     *
     * @param propertyName the name of the property to get the value of as a signed decimal long integer
     * @param defaultValue the value to be returned if parsing the value of the specified property name as a
     * signed decimal long integer fails or there is no value associated with the specified
     * property name in this
     * <code>ConfigurationService</code>
     *
     * @return the value of the property with the specified name in this
     * <code>ConfigurationService</code> as a signed decimal long integer;
     * <code>defaultValue</code> if parsing the value of the specified property name fails or no value
     * is associated in this <code>ConfigurationService</code> with the specified property name
     */
    @Override
    public long getLong(String propertyName, long defaultValue) {
        String stringValue = getString(propertyName);
        long longValue = defaultValue;

        if ((stringValue != null) && (!stringValue.isEmpty())) {
            try {
                longValue = Long.parseLong(stringValue);
            }
            catch (NumberFormatException ex) {
                Timber.e(ex, "%s does not appear to be a longinteger. Defaulting to %s",
                        propertyName, defaultValue);
            }
        }
        return longValue;
    }

    /**
     * Determines whether the property with the specified <code>propertyName</code> has been
     * previously declared as System
     *
     * @param propertyName the name of the property to verify
     *
     * @return true if someone at some point specified that property to be system. (This could
     * have been either through a call to setProperty(string, true)) or by setting the system
     * attribute in the xml conf file to true.
     */
    private boolean isSystemProperty(String propertyName) {
        return store.isSystemProperty(propertyName);
    }

    /**
     * Deletes the configuration file currently used by this implementation.
     */
    @Override
    public void purgeStoredConfiguration() {
        if (store != null) {
            for (String name : store.getPropertyNames(""))
                store.removeProperty(name);
        }
    }

    /**
     * Goes over all system properties and outputs their names and values for debug purposes.
     * Changed that system properties are printed in INFO level and this way they
     * are included in the beginning of every users log file.
     */
    private void debugPrintSystemProperties() {
        try {
            for (Map.Entry<Object, Object> e : System.getProperties().entrySet()) {
                String key = String.valueOf(e.getKey());
                String value = String.valueOf(e.getValue());
                Timber.i("System property: %s = %s", key, value);
            }
        }
        catch (RuntimeException e) {
            Timber.w(e, "An exception occurred while writing debug info");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void logConfigurationProperties(String excludePattern) {
        if (!TimberLog.isTraceEnable)
            return;

        Pattern exclusion = null;
        if (StringUtils.isNotEmpty(excludePattern)) {
            exclusion = Pattern.compile(excludePattern, Pattern.CASE_INSENSITIVE);
        }

        for (String p : getAllPropertyNames(excludePattern)) {
            Object v = getProperty(p);

            // Not sure if this can happen, but just in case...
            if (v == null)
                continue;

            if (exclusion != null && exclusion.matcher(p).find()) {
                v = "**********";
            }
            Timber.i("%s = %s", p, v);
        }
    }

    /**
     * Specifies the configuration store that this instance of the configuration service
     * implementation must use.
     *
     * @param clazz the {@link ConfigurationStore} that this configuration service instance has to use.
     */
    private void setConfigurationStore(Class<? extends ConfigurationStore> clazz) {
        if (!clazz.isInstance(store)) {
            Throwable exception = null;
            try {
                var constructor = clazz.getDeclaredConstructor();
                store = constructor.newInstance();
            }
            catch (IllegalAccessException | InstantiationException | NoSuchMethodException |
                   InvocationTargetException ex) {
                exception = ex;
            }

            if (exception != null)
                throw new RuntimeException(exception);
        }
    }

    /**
     * Loads the specified default properties maps from the Jitsi installation directory.
     * Typically, this file is to be called for the default properties and the admin overrides.
     */
    private void loadDefaultProperties() {
        String fileName = DEFAULT_PROPS_FILE_NAME;
        try {
            InputStream fileStream = Objects.requireNonNull(getClass().getClassLoader()).getResourceAsStream(fileName);
            if (fileStream == null) {
                Timber.i("Failed to find '%s' with class loader, will continue without it.", fileName);
                return;
            }

            Properties fileProps = new Properties();
            fileProps.load(fileStream);
            fileStream.close();

            // now get those properties and place them into the mutable and immutable properties maps.
            for (Map.Entry<Object, Object> entry : fileProps.entrySet()) {
                String name = (String) entry.getKey();
                String value = (String) entry.getValue();

                if (name == null || value == null || name.trim().isEmpty()) {
                    continue;
                }

                if (name.startsWith("*")) {
                    name = name.substring(1);
                    if (name.trim().isEmpty()) {
                        continue;
                    }

                    // it seems that we have a valid default immutable property
                    immutableDefaultProperties.put(name, value);

                    // in case this is an override, make sure we remove previous definitions of this property
                    defaultProperties.remove(name);
                }
                else {
                    // this property is a regular, mutable default property.
                    defaultProperties.put(name, value);

                    // in case this is an override, make sure we remove previous definitions of this property
                    immutableDefaultProperties.remove(name);
                }
            }
        }
        catch (Exception ex) {
            // we can function without defaults so we are just logging those.
            Timber.i("No defaults property file loaded: %s. Not a problem.", fileName);
            Timber.d(ex, "load exception");
        }
    }
}
