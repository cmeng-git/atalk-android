/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package org.atalk.android.gui.settings.notification;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import net.java.sip.communicator.service.notification.NotificationChangeListener;
import net.java.sip.communicator.service.notification.NotificationService;
import net.java.sip.communicator.service.notification.event.NotificationActionTypeEvent;
import net.java.sip.communicator.service.notification.event.NotificationEventTypeEvent;
import net.java.sip.communicator.util.ServiceUtils;

import org.atalk.android.BaseActivity;
import org.atalk.android.R;
import org.atalk.android.gui.AppGUIActivator;

/**
 * The <code>Activity</code> lists all notification events. When user selects one of them the details screen is opened.
 *
 * @author Pawel Domas
 * @author Eng Chong Meng
 */
public class NotificationSettings extends BaseActivity {
    /**
     * Notifications adapter.
     */
    private NotificationsAdapter adapter;

    /**
     * Notification service instance.
     */
    private NotificationService notificationService;

    /**
     * {@inheritDoc}
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.notificationService = ServiceUtils.getService(AppGUIActivator.bundleContext, NotificationService.class);
        setContentView(R.layout.list_layout);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list each time is displayed
        adapter = new NotificationsAdapter();
        ListView listView = findViewById(R.id.list);
        listView.setAdapter(adapter);
        // And start listening for updates
        notificationService.addNotificationChangeListener(adapter);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void onPause() {
        super.onPause();
        // Do not listen for changes when paused
        notificationService.removeNotificationChangeListener(adapter);
        adapter = null;
    }

    /**
     * Get the corresponding title string for the specified event.
     *
     * @param ctx Context
     * @param event Notification event
     *
     * @return the event title string
     */
    public static String getNotificationString(Context ctx, String event) {
        int resId = 0;
        switch (event) {
        case "BusyCall":
            resId = R.string.notificationconfig_event_BusyCall;
            break;
        case "CallSecurityError":
            resId = R.string.notificationconfig_event_CallSecurityError;
            break;
        case "CallSecurityOn":
            resId = R.string.notificationconfig_event_CallSecurityOn;
            break;
        case "Dialing":
            resId = R.string.notificationconfig_event_Dialing;
            break;
        case "HangUp":
            resId = R.string.notificationconfig_event_HangUp;
            break;
        case "IncomingCall":
            resId = R.string.notificationconfig_event_IncomingCall;
            break;
        case "IncomingFile":
            resId = R.string.notificationconfig_event_IncomingFile;
            break;
        case "IncomingInvitation":
            resId = R.string.notificationconfig_event_IncomingInvitation;
            break;
        case "IncomingMessage":
            resId = R.string.notificationconfig_event_IncomingMessage;
            break;
        case "MissedCall":
            resId = R.string.notificationconfig_event_MissedCall;
            break;
        case "OutgoingCall":
            resId = R.string.notificationconfig_event_OutgoingCall;
            break;
        case "ProactiveNotification":
            resId = R.string.notificationconfig_event_ProactiveNotification;
            break;
        case "SecurityMessage":
            resId = R.string.notificationconfig_event_SecurityMessage;
            break;
        }
        return ctx.getString(resId);
    }

    /**
     * Adapter lists all notification events.
     */
    class NotificationsAdapter extends BaseAdapter implements NotificationChangeListener {
        /**
         * List of event types
         */
        private final ArrayList<String> events = new ArrayList<>();

        /**
         * Map of events => eventType : eventName in ascending order by eventName
         */
        private final Map<String, String> sortedEvents = new TreeMap<>();

        /**
         * Creates new instance of <code>NotificationsAdapter</code>;
         * Values are sorted in ascending order by eventNames for user easy reference.
         */
        NotificationsAdapter() {
            Map<String, String> unSortedMap = new HashMap<>();
            for (String event : notificationService.getRegisteredEvents()) {
                unSortedMap.put(getNotificationString(NotificationSettings.this, event), event);
            }

            // sort and save copies in sortedEvents and events
            Map<String, String> sortedMap = new TreeMap<>(unSortedMap);
            for (Map.Entry<String, String> entry : sortedMap.entrySet()) {
                sortedEvents.put(entry.getValue(), entry.getKey());
                events.add(entry.getValue());
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int getCount() {
            return events.size();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Object getItem(int position) {
            return sortedEvents.get(events.get(position));
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public long getItemId(int position) {
            return position;
        }

        /**
         * {@inheritDoc}
         */
        @SuppressLint("ViewHolder")
        @Override
        public View getView(final int position, View rowView, ViewGroup parent) {
            //if (rowView == null) cmeng would not update properly the status on enter/return
            rowView = getLayoutInflater().inflate(R.layout.notification_item, parent, false);

            String eventType = events.get(position);
            rowView.setOnClickListener(v -> {
                Intent details = NotificationDetails.getIntent(NotificationSettings.this, eventType);
                startActivity(details);
            });

            TextView textView = rowView.findViewById(R.id.descriptor);
            textView.setText((String) getItem(position));

            CompoundButton enableBtn = rowView.findViewById(R.id.enable);
            enableBtn.setChecked(notificationService.isActive(eventType));

            enableBtn.setOnCheckedChangeListener((buttonView, isChecked)
                    -> notificationService.setActive(eventType, isChecked));
            return rowView;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void eventTypeAdded(final NotificationEventTypeEvent event) {
            runOnUiThread(() -> {
                events.add(event.getEventType());
                notifyDataSetChanged();
            });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void eventTypeRemoved(final NotificationEventTypeEvent event) {
            runOnUiThread(() -> {
                events.remove(event.getEventType());
                notifyDataSetChanged();
            });
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void actionAdded(NotificationActionTypeEvent event) {
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void actionRemoved(NotificationActionTypeEvent event) {
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void actionChanged(NotificationActionTypeEvent event) {
        }
    }
}
