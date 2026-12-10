/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package net.java.sip.communicator.service.protocol.event;

import java.beans.PropertyChangeEvent;

import net.java.sip.communicator.service.protocol.Call;

import org.jetbrains.annotations.NotNull;

/**
 * CallChangeEvent-s are triggered whenever a change occurs in a Call. Dispatched events may be of
 * one of the following types.
 *
 * CALL_STATE_CHANGE - indicates a change in the state of a Call.
 *
 * @author Emil Ivov
 * @author Eng Chong Meng
 */
public class CallChangeEvent extends PropertyChangeEvent {
    /**
     * The type of <code>CallChangeEvent</code> which indicates that the state of the associated
     * <code>Call</code> has changed.
     */
    public static final String CALL_STATE_CHANGE = "CallState";

    /**
     * The type of <code>CallChangeEvent</code> which indicates that there was some kind of change in
     * the participants in the associated <code>Call</code> (e.g. a <code>CallPeer</code> participating in
     * the <code>Call</code> has enabled or disabled video)
     */
    public static final String CALL_PARTICIPANTS_CHANGE = "CallParticipantsChanged";

    /**
     * Serial version UID.
     */
    private static final long serialVersionUID = 0L;

    /**
     * The <code>CallPeerChangeEvent</code>, if any, which is the cause for this <code>CallChangeEvent</code> to be fired.
     * For example, when the last <code>CallPeer</code> in a <code>Call</code> is disconnected, the <code>Call</code> will end.
     */
    private final CallPeerChangeEvent cause;

    /**
     * Creates a CallChangeEvent with the specified source, type, oldValue and newValue.
     *
     * @param source the peer that produced the event.
     * @param type the type of the event (the name of the property that has changed).
     * @param oldValue the value of the changed property before the event occurred
     * @param newValue current value of the changed property.
     */
    public CallChangeEvent(Call source, String type, Object oldValue, Object newValue) {
        this(source, type, oldValue, newValue, null);
    }

    /**
     * Creates a CallChangeEvent with the specified source, type, oldValue and newValue.
     *
     * @param source the peer that produced the event.
     * @param type the type of the event (the name of the property that has changed).
     * @param oldValue the value of the changed property before the event occurred
     * @param newValue current value of the changed property.
     * @param cause the event that causes this event, if any(null otherwise).
     */
    public CallChangeEvent(Call source, String type, Object oldValue, Object newValue, CallPeerChangeEvent cause) {
        super(source, type, oldValue, newValue);
        this.cause = cause;
    }

    /**
     * The event which was the cause for current event, like last peer removed from call will hangup
     * current call, if any, otherwise is null.
     *
     * @return <code>CallPeerChangeEvent</code> that represents the cause
     */
    public CallPeerChangeEvent getCause() {
        return cause;
    }

    /**
     * Returns the type of this event.
     *
     * @return a string containing the name of the property whose change this event is reflecting.
     */
    public String getEventType() {
        return getPropertyName();
    }

    private static String getCallChangeState(Object typeObj) {
        if (typeObj == null)
            return "null";

        String typeStr = typeObj.toString();
        typeStr = typeStr.substring(typeStr.lastIndexOf("CallState"));
        return typeStr;
    }

    /**
     * The Call on which the event has occurred.
     *
     * @return The Call on which the event has occurred.
     */
    public Call getSourceCall() {
        return (Call) getSource();
    }

    /**
     * Returns a String representation of this CallChangeEvent.
     *
     * @return A a String representation of this CallChangeEvent.
     */
    @NotNull
    @Override
    public String toString() {
        return "EventType: " + getEventType() + "; "
                + getCallChangeState(getOldValue()) + " => " + getCallChangeState(getNewValue());
   }
}
