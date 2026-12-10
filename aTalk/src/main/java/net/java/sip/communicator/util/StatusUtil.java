package net.java.sip.communicator.util;

import android.graphics.drawable.Drawable;

import androidx.appcompat.content.res.AppCompatResources;

import net.java.sip.communicator.service.protocol.PresenceStatus;
import net.java.sip.communicator.service.protocol.jabberconstants.JabberStatusEnum;

import org.atalk.android.R;
import org.atalk.android.aTalkApp;

public class StatusUtil {
    /**
     * Returns the image ResId corresponding to the given presence status.
     *
     * @param status The presence status.
     *
     * @return the image ResId corresponding to the given presence status.
     */
    public static Drawable getStatusIcon(PresenceStatus status) {
        int statusResId =  R.drawable.global_offline;
        if (status != null) {
            int connectivity = status.getStatus();

            if (connectivity < PresenceStatus.ONLINE_THRESHOLD) {
                statusResId = R.drawable.global_offline;
            }
            else if (connectivity < PresenceStatus.EXTENDED_AWAY_THRESHOLD) {
                statusResId = R.drawable.global_dnd;
            }
            else if (connectivity < PresenceStatus.AWAY_THRESHOLD) {
                // the special status On The Phone is state between DND and AWAY states.
                statusResId = R.drawable.global_extended_away;
            }
            else if (connectivity < PresenceStatus.AVAILABLE_THRESHOLD) {
                statusResId = R.drawable.global_away;
            }
            else if (connectivity < PresenceStatus.EAGER_TO_COMMUNICATE_THRESHOLD) {
                statusResId = R.drawable.global_online;
            }
            else if (connectivity < PresenceStatus.MAX_STATUS_VALUE) {
                statusResId = R.drawable.global_ffc;
            }
        }
        return AppCompatResources.getDrawable(aTalkApp.getInstance(), statusResId);
    }

    /**
     * Returns the image ResId corresponding to the given presence status.
     *
     * @param status The presence status.
     *
     * @return the image ResId corresponding to the given presence status.
     */
    public static Drawable getContactStatusIcon(PresenceStatus status) {
        int statusResId =  R.drawable.contact_offline;
        if (status != null) {
            int connectivity = status.getStatus();

            if (connectivity < PresenceStatus.ONLINE_THRESHOLD) {
                statusResId = R.drawable.contact_offline;
            }
            else if (connectivity < PresenceStatus.EXTENDED_AWAY_THRESHOLD) {
                statusResId = R.drawable.contact_dnd;
            }
            // the special status On The Phone is state between DND and AWAY states.
            else if (connectivity < PresenceStatus.AWAY_THRESHOLD) {
                String statusName = status.getStatusName();
                if (JabberStatusEnum.ON_THE_PHONE.equals(statusName))
                    statusResId = R.drawable.contact_otp;
                else if (JabberStatusEnum.IN_A_MEETING.equals(statusName))
                    statusResId = R.drawable.contact_meeting;
                else
                    statusResId = R.drawable.contact_extended_away;
            }
            else if (connectivity < PresenceStatus.AVAILABLE_THRESHOLD) {
                statusResId = R.drawable.contact_away;
            }
            else if (connectivity < PresenceStatus.EAGER_TO_COMMUNICATE_THRESHOLD) {
                statusResId = R.drawable.contact_online;
            }
            else if (connectivity < PresenceStatus.MAX_STATUS_VALUE) {
                statusResId = R.drawable.contact_ffc;
            }
        }
        return AppCompatResources.getDrawable(aTalkApp.getInstance(), statusResId);
    }
}
