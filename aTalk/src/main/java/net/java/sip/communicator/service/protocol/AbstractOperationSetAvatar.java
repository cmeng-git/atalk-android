/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package net.java.sip.communicator.service.protocol;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import net.java.sip.communicator.service.protocol.ServerStoredDetails.GenericDetail;
import net.java.sip.communicator.service.protocol.ServerStoredDetails.ImageDetail;
import net.java.sip.communicator.service.protocol.event.AvatarEvent;
import net.java.sip.communicator.service.protocol.event.AvatarListener;

import timber.log.Timber;

/**
 * Represents a default implementation of {@link OperationSetAvatar} in order to make it easier for
 * implementers to provide complete solutions while focusing on implementation-specific details.
 *
 * @author Damien Roth
 * @author Eng Chong Meng
 */
public abstract class AbstractOperationSetAvatar<T extends ProtocolProviderService>
        implements OperationSetAvatar {
    /**
     * The maximum avatar width. Zero mean no maximum
     */
    private final int maxWidth;

    /**
     * The maximum avatar height. Zero mean no maximum
     */
    private final int maxHeight;

    /**
     * The maximum avatar size. Zero mean no maximum
     */
    private final int maxSize;

    /**
     * The provider that created us.
     */
    private final T parentProvider;

    private final OperationSetServerStoredAccountInfo accountInfoOpSet;

    /**
     * The list of listeners interested in <code>AvatarEvent</code>s.
     */
    private final List<AvatarListener> avatarListeners = new ArrayList<>();

    protected AbstractOperationSetAvatar(T parentProvider,
            OperationSetServerStoredAccountInfo accountInfoOpSet, int maxWidth, int maxHeight,
            int maxSize) {
        this.parentProvider = parentProvider;
        this.accountInfoOpSet = accountInfoOpSet;

        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.maxSize = maxSize;
    }

    public int getMaxWidth() {
        return this.maxWidth;
    }

    public int getMaxHeight() {
        return this.maxHeight;
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public byte[] getAvatar() {
        return AccountInfoUtils.getImage(this.accountInfoOpSet);
    }

    /**
     * Update account avatar and publish the changes to server.
     * Use fireAvatarChanged() if caller only want to update user avatar.
     *
     * @param avatar image bytes of the new avatar
     */
    public void setAvatar(byte[] avatar) {
        ImageDetail oldDetail = null;
        ImageDetail newDetail = new ImageDetail("avatar", avatar);

        Iterator<GenericDetail> imageDetails = accountInfoOpSet.getDetails(ServerStoredDetails.ImageDetail.class);
        if (imageDetails.hasNext()) {
            oldDetail = (ImageDetail) imageDetails.next();
        }

        try {
            if (oldDetail == null)
                accountInfoOpSet.addDetail(newDetail);
            else
                accountInfoOpSet.replaceDetail(oldDetail, newDetail);
            accountInfoOpSet.save();
        } catch (OperationFailedException e) {
            Timber.w(e, "Unable to set new avatar");
        }
        fireAvatarChanged(avatar);
    }

    public void addAvatarListener(AvatarListener listener) {
        synchronized (avatarListeners) {
            if (!avatarListeners.contains(listener))
                avatarListeners.add(listener);
        }
    }

    public void removeAvatarListener(AvatarListener listener) {
        synchronized (avatarListeners) {
            avatarListeners.remove(listener);
        }
    }

    /**
     * Notifies all registered listeners of the new event.
     *
     * @param newAvatar the new avatar
     */
    public void fireAvatarChanged(byte[] newAvatar) {
        Collection<AvatarListener> listeners;
        synchronized (avatarListeners) {
            listeners = new ArrayList<>(avatarListeners);
        }

        if (!listeners.isEmpty()) {
            AvatarEvent event = new AvatarEvent(this, parentProvider, newAvatar);
            for (AvatarListener l : listeners)
                l.avatarChanged(event);
        }
    }
}
