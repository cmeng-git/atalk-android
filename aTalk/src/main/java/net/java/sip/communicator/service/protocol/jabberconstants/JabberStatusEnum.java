/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package net.java.sip.communicator.service.protocol.jabberconstants;

import java.util.LinkedList;
import java.util.List;

import net.java.sip.communicator.service.protocol.PresenceStatus;

import org.atalk.android.R;

/**
 * The <code>JabberStatusEnum</code> gives access to presence states for the Sip protocol. All status
 * icons corresponding to presence states are located with the help of the <code>imagePath</code> parameter
 *
 * @author Emil Ivov
 * @author Yana Stamcheva
 * @author Lubomir Marinov
 * @author Eng Chong Meng
 */
public class JabberStatusEnum {
    /**
     * The Online status. Indicate that the user is able and willing to communicate.
     */
    public static final String AVAILABLE = "Available";

    /**
     * The Away status. Indicates that the user has connectivity but might not be able to
     * immediately act upon initiation of communication.
     */
    public static final String AWAY = "Away";

    /**
     * The DND status. Indicates that the user has connectivity but prefers not to be contacted.
     */
    public static final String DO_NOT_DISTURB = "Do Not Disturb";

    /**
     * The Free For Chat status. Indicates that the user is eager to communicate.
     */
    public static final String FREE_FOR_CHAT = "Free For Chat";

    /**
     * On The Phone Chat status. Indicates that the user is talking to the phone.
     */
    public static final String ON_THE_PHONE = "On the phone";

    /**
     * In meeting Chat status. Indicates that the user is in meeting.
     */
    public static final String IN_A_MEETING = "In a meeting";

    /**
     * The Free For Chat status. Indicates that the user is eager to communicate.
     */
    public static final String EXTENDED_AWAY = "Extended Away";

    /**
     * Indicates an Offline status or status with 0 connectivity.
     */
    public static final String OFFLINE = "Offline";

    /**
     * The Unknown status. Indicate that we don't know if the user is present or not.
     */
    public static final String UNKNOWN = "Unknown";

    /**
     * The Online status. Indicate that the user is able and willing to communicate.
     */
    private final JabberPresenceStatus availableStatus;

    /**
     * The Away status. Indicates that the user has connectivity but might not be able to
     * immediately act upon initiation of communication.
     */
    private final JabberPresenceStatus awayStatus;

    /**
     * The DND status. Indicates that the user has connectivity but prefers not to be contacted.
     */
    private final JabberPresenceStatus doNotDisturbStatus;

    /**
     * The Free For Chat status. Indicates that the user is eager to communicate.
     */
    private final JabberPresenceStatus freeForChatStatus;

    /**
     * Indicates an Offline status or status with 0 connectivity.
     */
    private final JabberPresenceStatus offlineStatus;

    /**
     * Indicates an On The Phone status.
     */
    private final JabberPresenceStatus onThePhoneStatus;

    /**
     * Indicates an On The Phone status.
     */
    private final JabberPresenceStatus inMeetingStatus;

    /**
     * Indicates an Extended Away status or status.
     */
    private final JabberPresenceStatus extendedAwayStatus;

    /**
     * The supported status set stores all statuses supported by this protocol implementation.
     */
    public final List<PresenceStatus> supportedStatusSet = new LinkedList<>();

    /**
     * The Unknown status. Indicate that we don't know if the user is present or not.
     */
    private final JabberPresenceStatus unknownStatus;

    private static JabberStatusEnum statusEnum;

    /**
     * Returns an instance of JabberStatusEnum.
     *
     * @return the newly created JabberStatusEnum instance.
     */
    public static JabberStatusEnum getJabberStatusEnum() {
        if (statusEnum == null) {
            statusEnum = new JabberStatusEnum();
        }
        return statusEnum;
    }

    /**
     * Creates a new instance of JabberStatusEnum
     */
    private JabberStatusEnum() {
        offlineStatus = new JabberPresenceStatus(0, OFFLINE, R.drawable.jabber_status_offline);
        doNotDisturbStatus = new JabberPresenceStatus(30, DO_NOT_DISTURB, R.drawable.jabber_status_dnd);
        onThePhoneStatus = new JabberPresenceStatus(31, ON_THE_PHONE, R.drawable.jabber_status_phone);
        inMeetingStatus = new JabberPresenceStatus(32, IN_A_MEETING, R.drawable.jabber_status_phone);
        extendedAwayStatus = new JabberPresenceStatus(35, EXTENDED_AWAY, R.drawable.jabber_status_xa);
        awayStatus = new JabberPresenceStatus(40, AWAY, R.drawable.jabber_status_away);
        availableStatus = new JabberPresenceStatus(65, AVAILABLE, R.drawable.jabber_status_online);
        freeForChatStatus = new JabberPresenceStatus(85, FREE_FOR_CHAT, R.drawable.jabber_status_ffc);
        unknownStatus = new JabberPresenceStatus(1, UNKNOWN, R.drawable.jabber_status_offline);

        // Initialize the list of supported status states.
        supportedStatusSet.add(freeForChatStatus);
        supportedStatusSet.add(availableStatus);
        supportedStatusSet.add(awayStatus);
        supportedStatusSet.add(onThePhoneStatus);
        supportedStatusSet.add(inMeetingStatus);
        supportedStatusSet.add(extendedAwayStatus);
        supportedStatusSet.add(doNotDisturbStatus);
        supportedStatusSet.add(offlineStatus);
    }

    /**
     * Returns the offline Jabber status.
     *
     * @param statusName the name of the status.
     *
     * @return the offline Jabber status.
     */
    public JabberPresenceStatus getStatus(String statusName) {
        switch (statusName) {
        case AVAILABLE:
            return availableStatus;
        case OFFLINE:
            return offlineStatus;
        case FREE_FOR_CHAT:
            return freeForChatStatus;
        case DO_NOT_DISTURB:
            return doNotDisturbStatus;
        case AWAY:
            return awayStatus;
        case ON_THE_PHONE:
            return onThePhoneStatus;
        case IN_A_MEETING:
            return inMeetingStatus;
        case EXTENDED_AWAY:
            return extendedAwayStatus;
        default:
            return unknownStatus;
        }
    }

    /**
     * Returns an iterator over all status instances supported by the sip provider.
     *
     * @return an <code>Iterator</code> over all status instances supported by the sip provider.
     */
    public List<PresenceStatus> getSupportedStatusSet() {
        return supportedStatusSet;
    }

    /**
     * An implementation of <code>PresenceStatus</code> that enumerates all states that a Jabber contact
     * can currently have.
     */
    private static class JabberPresenceStatus extends PresenceStatus {
        /**
         * Creates an instance of <code>JabberPresenceStatus</code> with the specified parameters.
         *
         * @param status the connectivity level of the new presence status instance
         * @param statusName the name of the presence status.
         * @param statusIcon the drawable icon associated with this status
         */
        private JabberPresenceStatus(int status, String statusName, int statusIcon) {
            super(status, statusName, statusIcon);
        }
    }
}
