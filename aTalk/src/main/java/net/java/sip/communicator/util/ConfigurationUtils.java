/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package net.java.sip.communicator.util;

import static org.atalk.android.gui.settings.QuietTimeFragment.P_KEY_QUIET_HOURS_ENABLE;
import static org.atalk.android.gui.settings.QuietTimeFragment.P_KEY_QUIET_HOURS_END;
import static org.atalk.android.gui.settings.QuietTimeFragment.P_KEY_QUIET_HOURS_START;
import static org.atalk.android.gui.settings.SettingsFragment.P_KEY_HEADS_UP_ENABLE;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Collection;

import net.java.sip.communicator.impl.msghistory.MessageHistoryActivator;
import net.java.sip.communicator.impl.protocol.jabber.OperationSetContactCapabilitiesJabberImpl;
import net.java.sip.communicator.service.msghistory.MessageHistoryService;
import net.java.sip.communicator.service.protocol.AccountID;
import net.java.sip.communicator.service.protocol.ChatRoom;
import net.java.sip.communicator.service.protocol.Contact;
import net.java.sip.communicator.service.protocol.ProtocolProviderService;
import net.java.sip.communicator.util.account.AccountUtils;

import org.atalk.android.R;
import org.atalk.android.aTalkApp;
import org.atalk.android.gui.chat.ChatFragment;
import org.atalk.android.gui.chat.ChatSession;
import org.atalk.android.gui.settings.SettingsFragment;
import org.atalk.android.gui.settings.TimePreference;
import org.atalk.android.gui.util.ThemeHelper;
import org.atalk.android.gui.util.ThemeHelper.Theme;
import org.atalk.android.gui.webview.WebViewFragment;
import org.atalk.impl.configuration.SQLiteConfigurationStore;
import org.atalk.persistance.DatabaseBackend;
import org.atalk.service.configuration.ConfigurationService;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;

import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.roster.Roster;

import org.jivesoftware.smackx.chatstates.ChatStateManager;
import org.jivesoftware.smackx.disco.ServiceDiscoveryManager;
import org.jivesoftware.smackx.receipts.DeliveryReceipt;
import org.jivesoftware.smackx.receipts.DeliveryReceiptManager;

import org.jxmpp.jid.Jid;

import space.dynomake.libretranslate.ApiProviders;
import space.dynomake.libretranslate.Translator;
import timber.log.Timber;

/**
 * Cares about all common configurations. Storing and retrieving configuration values.
 *
 * @author Yana Stamcheva
 * @author Damian Minkov
 * @author Eng Chong Meng
 */
public class ConfigurationUtils {
    /**
     * The Web View access page
     */
    private static String mWebPage;

    /**
     * The Translation Server url.
     */
    private static String mTranslateServer;
    private static String mTranslateServerApikey = null;

    /**
     * Indicates if the offline contacts are shown.
     */
    private static boolean isShowOffline = true;

    /**
     * Indicates if aTalk will auto start on device reboot.
     */
    private static boolean isAutoStartOnBoot = false;

    /**
     * Indicates if TTS is enabled.
     */
    private static boolean isTtsEnable = false;

    /**
     * Indicates if message delivery receipt should be sent.
     */
    private static boolean isSendMessageDeliveryReceipt = true;

    /**
     * Indicates if chat state notifications should be sent.
     */
    private static boolean isSendChatStateNotifications = true;

    /**
     * Indicates if is send thumbnail option is offer during image file transfer.
     */
    private static boolean isSendThumbnail = true;

    /**
     * Indicates if presence subscription mode is auto approval.
     */
    private static boolean isPresenceSubscribeAuto = true;

    /**
     * Indicates whether we will leave chat room on window closing.
     */
    private static boolean isLeaveChatRoomOnWindowCloseEnabled;

    /**
     * Indicates if the history should be shown in the chat window.
     */
    private static boolean isHistoryShown;

    /**
     * Initial default wait time for incoming message alert to end before start TTS
     */
    private static int ttsDelay = 1200;

    /**
     * The size of the chat history to show in chat window.
     */
    private static int chatHistorySize;

    /**
     * The auto accept file size.
     */
    private static int acceptFileSize;

    /**
     * Indicates if the add contact functionality is disabled.
     */
    private static boolean isAddContactDisabled;

    /**
     * Indicates if the create group functionality is disabled.
     */
    private static boolean isCreateGroupDisabled;

    private static boolean isExpertSettingDisabled;
    private static boolean isProvisioningDisabled;

    private static boolean isQuiteHoursEnable = true;
    private static Long quiteHoursStart = 0L;
    private static Long quiteHoursEnd = 0L;

    private static boolean isHeadsUpEnable = true;

    /**
     * The configuration service.
     */
    public static ConfigurationService mConfigService;

    /**
     * whether to show the status changed message in chat history area.
     */
    private static boolean showStatusChangedInChat = false;

    /**
     * When enabled, allow to use the additional phone numbers to route video calls and desktop
     * sharing through it if possible.
     */
    private static boolean routeVideoAndDesktopUsingPhoneNumber = false;

    /**
     * Hide extended away status.
     */
    private static boolean hideExtendedAwayStatus = false;

    /**
     * The names of the configuration properties.
     */
    private static final String pAcceptFileSize = "gui.AUTO_ACCEPT_FILE_SIZE";
    public static final String pAutoStart = "gui.AUTO_START_ON_REBOOT";
    private static final String pChatHistorySize = "gui.MESSAGE_HISTORY_SIZE";
    private static final String pHideExtendedAwayStatus = "protocol.globalstatus.HIDE_EXTENDED_AWAY_STATUS";
    private static final String pLeaveChatRoomOnWindowClose = "gui.LEAVE_CHATROOM_ON_WINDOW_CLOSE";
    private static final String pMessageDeliveryReceipt = "gui.SEND_MESSAGE_DELIVERY_RECEIPT";
    private static final String pMessageHistoryShown = "gui.IS_MESSAGE_HISTORY_SHOWN";
    private static final String pPresenceSubscribeAuto = "gui.PRESENCE_SUBSCRIBE_MODE_AUTO";
    public static final String pQuiteHoursEnable = P_KEY_QUIET_HOURS_ENABLE;
    public static final String pQuiteHoursStart = P_KEY_QUIET_HOURS_START;
    public static final String pQuiteHoursEnd = P_KEY_QUIET_HOURS_END;
    private static final String pRouteVideoAndDesktopUsingPhoneNumber = "gui.ROUTE_VIDEO_AND_DESKTOP_TO_PNONENUMBER";
    private static final String pSendThumbnail = "gui.sendThumbnail";
    private static final String pShowStatusChangedInChat = "gui.SHOW_STATUS_CHANGED_IN_CHAT";
    public static final String pTTSEnable = "gui.TTS_ENABLE";
    public static final String pTTSDelay = "gui.TTS_DELAY";
    private static final String pTypingNotification = "gui.SEND_TYPING_NOTIFICATIONS_ENABLED";
    public static final String pWebPage = "gui.WEB_PAGE_ACCESS";
    public static final String pTranslateUrl = "gui.TRANSLATE_URL";
    public static final String pTranslateApikey = "gui.TRANSLATE_APIKEY";
    private static final String pHeadsUpEnable = P_KEY_HEADS_UP_ENABLE;

    private static SQLiteDatabase mDB;
    private static final ContentValues contentValues = new ContentValues();

    /**
     * Loads all user interface configurations.
     */
    public static void loadGuiConfigurations() {
        // Do it here one more time, sometime see accessing preference crash with configService == null
        mConfigService = UtilActivator.getConfigurationService();
        if (mConfigService == null) {
            Timber.e("UtilActivator.getConfigurationService() returns null");
            return;
        }

        mConfigService.addPropertyChangeListener(new ConfigurationChangeListener());
        mDB = DatabaseBackend.getWritableDB();

        // Init the aTalk app Theme before any activity use
        initAppTheme();

        // Load the UI language last selected by user or default to system language
        // Already defined in aTalkApp#attachBaseContext()
        // String language = mConfigService.getString(P_KEY_LOCALE, "");
        // LocaleHelper.setLanguage(language);

        // Load the "webPage" property.
        mWebPage = mConfigService.getString(pWebPage);
        if (StringUtils.isEmpty(mWebPage)
                || mWebPage.equals(aTalkApp.getResString(R.string.settings_webView_summary_old))) {
            mWebPage = aTalkApp.getResString(R.string.settings_webView_summary);
        }

        mTranslateServer = mConfigService.getString(pTranslateUrl);
        mTranslateServerApikey = mConfigService.getString(pTranslateApikey);

        // Load the "isAutoStartOnBoot" property.
        isAutoStartOnBoot = mConfigService.getBoolean(pAutoStart, isAutoStartOnBoot);

        // Load the "isTtsEnable" and delay property.
        isTtsEnable = mConfigService.getBoolean(pTTSEnable, isTtsEnable());
        ttsDelay = mConfigService.getInt(pTTSDelay, ttsDelay);

        // Load the "showOffline" property.
        isShowOffline = mConfigService.getBoolean("gui.showOffline", isShowOffline);

        // Load the "isSendMessageDeliveryReceipt" property.
        isSendMessageDeliveryReceipt = mConfigService.getBoolean(pMessageDeliveryReceipt, isSendMessageDeliveryReceipt);

        // Load the "sendTypingNotifications" property.
        isSendChatStateNotifications = mConfigService.getBoolean(pTypingNotification, true);

        // Load the "sendThumbnail" property.
        String sendThumbNail = mConfigService.getString(pSendThumbnail);
        if (StringUtils.isNotEmpty(sendThumbNail)) {
            isSendThumbnail = Boolean.parseBoolean(sendThumbNail);
        }

        // Load the "isPresenceSubscribeMode" property.
        isPresenceSubscribeAuto = mConfigService.getBoolean(pPresenceSubscribeAuto, isPresenceSubscribeAuto);

        // Load the "isLeaveChatroomOnWindowCloseEnabled" property.
        isLeaveChatRoomOnWindowCloseEnabled = mConfigService.getBoolean(pLeaveChatRoomOnWindowClose, false);

        // Load the "isHistoryShown" property.
        isHistoryShown = mConfigService.getBoolean(pMessageHistoryShown, true);

        // Load the "acceptFileSize" property.
        String fileSize = mConfigService.getString(pAcceptFileSize, aTalkApp.getResString(R.string.auto_accept_filesize));
        acceptFileSize = Integer.parseInt(fileSize);

        // Load the "chatHistorySize" property.
        String chatHistorySizeString = mConfigService.getString(pChatHistorySize, "30");
        chatHistorySize = Integer.parseInt(chatHistorySizeString);

        // Load the "ADD_CONTACT_DISABLED" property.
        isExpertSettingDisabled = mConfigService.getBoolean("gui.EXPERT_SETTING_DISABLED", false);
        isProvisioningDisabled = mConfigService.getBoolean("gui.PROVISIONING_DISABLED", false);

        // Load the "ADD_CONTACT_DISABLED" property.
        isAddContactDisabled = mConfigService.getBoolean("gui.contactlist.CONTACT_ADD_DISABLED", false);

        // Load the "CREATE_GROUP_DISABLED" property.
        isCreateGroupDisabled = mConfigService.getBoolean("gui.contactlist.CREATE_GROUP_DISABLED", false);

        showStatusChangedInChat = mConfigService.getBoolean(pShowStatusChangedInChat, showStatusChangedInChat);
        routeVideoAndDesktopUsingPhoneNumber
                = mConfigService.getBoolean(pRouteVideoAndDesktopUsingPhoneNumber, routeVideoAndDesktopUsingPhoneNumber);
        hideExtendedAwayStatus = mConfigService.getBoolean(pHideExtendedAwayStatus, false);

        // Quite Time settings
        isQuiteHoursEnable = mConfigService.getBoolean(pQuiteHoursEnable, true);
        quiteHoursStart = mConfigService.getLong(pQuiteHoursStart, TimePreference.DEFAULT_VALUE);
        quiteHoursEnd = mConfigService.getLong(pQuiteHoursEnd, TimePreference.DEFAULT_VALUE);

        isHeadsUpEnable = mConfigService.getBoolean(pHeadsUpEnable, true);
    }

    /**
     * Return TRUE if "showOffline" property is true, otherwise - return FALSE. Indicates to the
     * user interface whether offline user should be shown in the contact list or not.
     *
     * @return TRUE if "showOffline" property is true, otherwise - return FALSE.
     */
    public static boolean isShowOffline() {
        return isShowOffline;
    }

    /**
     * Return TRUE if "iaAuotStart" property is true, otherwise - return FALSE.
     * Indicates if aTalk will auto start on device reboot.
     *
     * @return TRUE if "iaAuotStart" property is true, otherwise - return FALSE.
     */
    public static boolean isAutoStartEnable() {
        return isAutoStartOnBoot;
    }

    /**
     * Updates the "isAutoStartOnBoot" property through the <code>ConfigurationService</code>.
     *
     * @param autoStart {@code true} to auto start aTalk on device reboot
     */
    public static void setAutoStart(boolean autoStart) {
        isAutoStartOnBoot = autoStart;
        if (mConfigService != null)
            mConfigService.setProperty(pAutoStart, Boolean.toString(autoStart));
    }

    /**
     * Return TRUE if "isTtsEnable" property is true, otherwise - return FALSE.
     * Indicates if TTS is enabled.
     *
     * @return TRUE if "isTtsEnable" property is true, otherwise - return FALSE.
     */
    public static boolean isTtsEnable() {
        return isTtsEnable;
    }

    /**
     * Updates the "isTtsEnable" property through the <code>ConfigurationService</code>.
     *
     * @param ttsEnable {@code true} to enable tts option
     */
    public static void setTtsEnable(boolean ttsEnable) {
        isTtsEnable = ttsEnable;
        mConfigService.setProperty(pTTSEnable, Boolean.toString(ttsEnable));
    }

    public static int getTtsDelay() {
        return ttsDelay;
    }

    /**
     * Updates the "isTtsEnable" property through the <code>ConfigurationService</code>.
     *
     * @param delay is the amount of time to wait before start the TTS
     */
    public static void setTtsDelay(int delay) {
        ttsDelay = delay;
        mConfigService.setProperty(pTTSDelay, delay);
    }

    /**
     * Return TRUE if "sendMessageDeliveryReceipt" property is true, otherwise - return FALSE.
     * Indicates to the user interface whether message delivery receipts are enabled or disabled.
     *
     * @return TRUE if "sendTypingNotifications" property is true, otherwise - return FALSE.
     */
    public static boolean isSendMessageDeliveryReceipt() {
        return isSendMessageDeliveryReceipt;
    }

    /**
     * Updates the "sendChatStateNotifications" property through the <code>ConfigurationService</code>.
     *
     * @param isDeliveryReceipt {@code true} to indicate that message delivery receipts are enabled,
     * {@code false} otherwise.
     */
    public static void setSendMessageDeliveryReceipt(boolean isDeliveryReceipt) {
        isSendMessageDeliveryReceipt = isDeliveryReceipt;
        mConfigService.setProperty(pMessageDeliveryReceipt, Boolean.toString(isDeliveryReceipt));
        updateDeliveryReceiptFeature(isDeliveryReceipt);
    }

    /**
     * Return TRUE if "sendChatStateNotifications" property is true, otherwise - return FALSE.
     * Indicates to the user interface whether chat state notifications are enabled or disabled.
     *
     * @return TRUE if "sendTypingNotifications" property is true, otherwise - return FALSE.
     */
    public static boolean isSendChatStateNotifications() {
        return isSendChatStateNotifications;
    }

    /**
     * Updates the "sendChatStateNotifications" property through the <code>ConfigurationService</code>.
     *
     * @param isChatStateNotification {@code true} to indicate that chat state notifications are enabled,
     * {@code false} otherwise.
     */
    public static void setSendChatStateNotifications(boolean isChatStateNotification) {
        isSendChatStateNotifications = isChatStateNotification;
        mConfigService.setProperty(pTypingNotification, Boolean.toString(isChatStateNotification));
        updateChatStateCapsFeature(isChatStateNotification);
    }

    /**
     * Return TRUE if "sendChatStateNotifications" property is true, otherwise - return FALSE.
     * Indicates to the user interface whether chat state notifications are enabled or disabled.
     *
     * @return TRUE if "sendTypingNotifications" property is true, otherwise - return FALSE.
     */
    public static boolean isSendThumbnail() {
        return isSendThumbnail;
    }

    /**
     * Updates the "sendChatStateNotifications" property through the <code>ConfigurationService</code>.
     *
     * @param sendThumbnail {@code true} to indicate that chat state notifications are enabled,
     * {@code false} otherwise.
     */
    public static void setSendThumbnail(boolean sendThumbnail) {
        isSendThumbnail = sendThumbnail;
        mConfigService.setProperty(pSendThumbnail, Boolean.toString(isSendThumbnail));
    }

    /**
     * Check to see the file size specified is autoAcceptable:
     * 1. size > 0
     * 2. acceptFileSize != 0 (never)
     * 3. size <= acceptFileSize
     *
     * @param size current file size
     *
     * @return true is auto accept to download
     */
    public static boolean isAutoAcceptFile(long size) {
        return (size > 0) && (acceptFileSize != 0) && (size <= acceptFileSize);
    }

    /**
     * The maximum file size that user will automatically accept for download.
     *
     * @return the auto accept file size.
     */
    public static long getAutoAcceptFileSize() {
        return acceptFileSize;
    }

    /**
     * Updates the "acceptFileSize" property through the <code>ConfigurationService</code>.
     *
     * @param fileSize indicates if the maximum file size for auto accept.
     */
    public static void setAutoAcceptFileSizeSize(int fileSize) {
        acceptFileSize = fileSize;
        mConfigService.setProperty(pAcceptFileSize, Integer.toString(acceptFileSize));
    }

    /**
     * Return TRUE if "isPresenceSubscribeAuto" property is true, otherwise - return FALSE.
     * Indicates to user whether presence subscription mode is auto or manual approval.
     *
     * @return TRUE if "isPresenceSubscribeAuto" property is true, otherwise - return FALSE.
     */
    public static boolean isPresenceSubscribeAuto() {
        return isPresenceSubscribeAuto;
    }

    /**
     * Updates the "isPresenceSubscribeAuto" property through the <code>ConfigurationService</code>.
     *
     * @param presenceSubscribeAuto {@code true} to indicate that chat state notifications are enabled,
     * {@code false} otherwise.
     */
    public static void setPresenceSubscribeAuto(boolean presenceSubscribeAuto) {
        isPresenceSubscribeAuto = presenceSubscribeAuto;
        mConfigService.setProperty(pPresenceSubscribeAuto, Boolean.toString(presenceSubscribeAuto));
        if (presenceSubscribeAuto)
            Roster.setDefaultSubscriptionMode(Roster.SubscriptionMode.accept_all);
        else
            Roster.setDefaultSubscriptionMode(Roster.SubscriptionMode.manual);
    }

    /**
     * Returns {@code true} if the "isLeaveChatRoomOnWindowCloseEnabled" property is true,
     * otherwise - returns {@code false}. Indicates to the user interface whether when
     * closing the chat window we would leave the chat room.
     *
     * @return {@code true} if the "isLeaveChatRoomOnWindowCloseEnabled" property is true,
     * otherwise - returns {@code false}.
     */
    public static boolean isLeaveChatRoomOnWindowCloseEnabled() {
        return isLeaveChatRoomOnWindowCloseEnabled;
    }

    /**
     * Updates the "isLeaveChatRoomOnWindowClose" property through the <code>ConfigurationService</code>.
     *
     * @param isLeave indicates whether to leave chat room on window close.
     */
    public static void setLeaveChatRoomOnWindowClose(boolean isLeave) {
        isLeaveChatRoomOnWindowCloseEnabled = isLeave;
        mConfigService.setProperty(pLeaveChatRoomOnWindowClose, Boolean.toString(isLeaveChatRoomOnWindowCloseEnabled));
    }

    /**
     * Returns {@code true} if the "isHistoryShown" property is true, otherwise - returns
     * {@code false}. Indicates to the user whether the history is shown in the chat window.
     *
     * @return {@code true} if the "isHistoryShown" property is true, otherwise - returns {@code false}.
     */
    public static boolean isHistoryShown() {
        return isHistoryShown;
    }

    /**
     * Updates the "isHistoryShown" property through the <code>ConfigurationService</code>.
     *
     * @param isShown indicates if the message history is shown
     */
    public static void setHistoryShown(boolean isShown) {
        isHistoryShown = isShown;
        mConfigService.setProperty(pMessageHistoryShown, Boolean.toString(isHistoryShown));
    }

    /**
     * Returns {@code true} if the "ADD_CONTACT_DISABLED" property is true, otherwise - returns {@code false}..
     *
     * @return {@code true} if the "ADD_CONTACT_DISABLED" property is true, otherwise - returns {@code false}.
     */
    public static boolean isAddContactDisabled() {
        return isAddContactDisabled;
    }

    /**
     * Returns {@code true} if the "CREATE_GROUP_DISABLED" property is true, otherwise - returns {@code false} ..
     *
     * @return {@code true} if the "CREATE_GROUP_DISABLED" property is true, otherwise - returns {@code false}
     * .
     */
    public static boolean isCreateGroupDisabled() {
        return isCreateGroupDisabled;
    }

    public static boolean isExpertSettingDisabled() {
        return isExpertSettingDisabled;
    }

    public static boolean isProvisioningDisabled() {
        return isProvisioningDisabled;
    }

    /**
     * Returns the number of messages from chat history that would be shown in the chat window.
     *
     * @return the number of messages from chat history that would be shown in the chat window.
     */
    public static String getWebPage() {
        WebViewFragment.initWebView();
        return StringUtils.isBlank(mWebPage)
                ? aTalkApp.getResString(R.string.settings_webView_summary) : mWebPage;
    }

    /**
     * Updates the "webPage" property through the <code>ConfigurationService</code>.
     *
     * @param webPage the web page for access.
     */
    public static void setWebPage(String webPage) {
        mWebPage = StringUtils.isEmpty(webPage) ? webPage : webPage.trim();
        mConfigService.setProperty(pWebPage, webPage);
    }

    /**
     * Updates the "translateUrl" property via the <code>ConfigurationService</code>.
     *
     * @param url the server url providing the translation service.
     */
    public static void setTranslateServerUrl(String url) {
        String URL = StringUtils.isEmpty(url) ? ApiProviders.API_URL_FEDILAB : url;
        mConfigService.setProperty(pTranslateUrl, URL);
        mTranslateServer = URL;
        Translator.setUrlApi(URL);
    }

    public static String getTranslateServerUrl() {
        return StringUtils.isEmpty(mTranslateServer) ? ApiProviders.API_URL_FEDILAB : mTranslateServer;
    }

    /**
     * Updates the "translateUrl" property via the <code>ConfigurationService</code>.
     *
     * @param apikey the apikey for the server providing the translation service.
     */
    public static void setTranslateServerApikey(String apikey) {
        mConfigService.setProperty(pTranslateApikey, apikey);
        mTranslateServerApikey = apikey;
        Translator.setApiKey(apikey);
    }

    public static String getTranslateServerApikey() {
        return StringUtils.isEmpty(mTranslateServerApikey) ? null : mTranslateServerApikey;
    }

    /**
     * Returns the number of messages from chat history that would be shown in the chat window.
     *
     * @return the number of messages from chat history that would be shown in the chat window.
     */
    public static int getChatHistorySize() {
        return chatHistorySize;
    }

    /**
     * Updates the "chatHistorySize" property through the <code>ConfigurationService</code>.
     *
     * @param historySize indicates if the history logging is enabled.
     */
    public static void setChatHistorySize(int historySize) {
        chatHistorySize = historySize;
        mConfigService.setProperty(pChatHistorySize, Integer.toString(chatHistorySize));
    }


    /**
     * Returns {@code true} if Quite Hours is enabled
     *
     * @return {@code true} if Quite Hours is enabled, {@code false} otherwise.
     */
    public static boolean isQuiteHoursEnable() {
        return isQuiteHoursEnable;
    }

    /**
     * Updates the Quite Hours property.
     *
     * @param isEnabled indicates whether to enable or disable quite hours.
     */
    public static void setQuiteHoursEnable(boolean isEnabled) {
        isQuiteHoursEnable = isEnabled;
        mConfigService.setProperty(pQuiteHoursEnable, Boolean.toString(isEnabled));
    }

    /**
     * Returns Quite Hours start time.
     *
     * @return {@code true} get the Quite Hours start time.
     */
    public static long getQuiteHoursStart() {
        return quiteHoursStart;
    }

    /**
     * Updates the Quite Hours start time
     *
     * @param time is the quite hours start time.
     */
    public static void setQuiteHoursStart(long time) {
        quiteHoursStart = time;
        mConfigService.setProperty(pQuiteHoursStart, time);
    }

    /**
     * Returns Quite Hours end time.
     *
     * @return {@code true} get the Quite Hours end time.
     */
    public static long getQuiteHoursEnd() {
        return quiteHoursEnd;
    }

    /**
     * Updates the Quite Hours end time
     *
     * @param time is the quite hours end time.
     */
    public static void setQuiteHoursEnd(long time) {
        quiteHoursEnd = time;
        mConfigService.setProperty(pQuiteHoursEnd, time);
    }

    /**
     * Return TRUE if "sendChatStateNotifications" property is true, otherwise - return FALSE.
     * Indicates to the user interface whether chat state notifications are enabled or disabled.
     *
     * @return TRUE if "sendTypingNotifications" property is true, otherwise - return FALSE.
     */
    public static boolean isHeadsUpEnable() {
        return isHeadsUpEnable;
    }

    /**
     * Updates the "sendChatStateNotifications" property through the <code>ConfigurationService</code>.
     *
     * @param headsUp {@code true} to indicate HeadUp notifications are enabled,
     * {@code false} otherwise.
     */
    public static void setHeadsUp(boolean headsUp) {
        isHeadsUpEnable = headsUp;
        mConfigService.setProperty(pHeadsUpEnable, Boolean.toString(isHeadsUpEnable));
    }

    /**
     * Returns {@code true} if status changed should be shown in chat history area, {@code false} otherwise.
     *
     * @return {@code true} if status changed should be shown in chat history area, {@code false} otherwise.
     */
    public static boolean isShowStatusChangedInChat() {
        return showStatusChangedInChat;
    }

    /**
     * Whether allow to use additional phone numbers to route video calls and desktop sharing through it.
     *
     * @return whether allow to use additional phone numbers to route video calls and desktop sharing through it.
     */
    public static boolean isRouteVideoAndDesktopUsingPhoneNumberEnabled() {
        return routeVideoAndDesktopUsingPhoneNumber;
    }

    /**
     * Whether to hide extended away status from global menu.
     *
     * @return whether to hide extended away status.
     */
    public static boolean isHideExtendedAwayStatus() {
        return hideExtendedAwayStatus;
    }

    /**
     * Updates the "showOffline" property through the <code>ConfigurationService</code>.
     *
     * @param isShowOffline {@code true} to indicate that the offline users should be shown, {@code false} otherwise.
     */
    public static void setShowOffline(boolean isShowOffline) {
        ConfigurationUtils.isShowOffline = isShowOffline;
        mConfigService.setProperty("gui.showOffline", Boolean.toString(isShowOffline));
    }

    /**
     * Saves the popup handler choice made by the user.
     *
     * @param handler the handler which will be used
     */
    public static void setPopupHandlerConfig(String handler) {
        mConfigService.setProperty("systray.POPUP_HANDLER", handler);
    }

    /**
     * Initialize aTalk app Theme;default to Theme.DARK if not defined
     */
    public static void initAppTheme() {
        Theme theme;
        int themeValue = mConfigService.getInt(SettingsFragment.P_KEY_THEME, Theme.DARK.ordinal());
        if (themeValue == Theme.DARK.ordinal() || themeValue == android.R.style.Theme) {
            theme = Theme.DARK;
        }
        else {
            theme = Theme.LIGHT;
        }
        ThemeHelper.setAppTheme(theme);
    }

    /**
     * Updates the value of a contact option property through the <code>ConfigurationService</code>.
     * The property-value pair is stored a JSONObject element in contact options
     *
     * @param contactJid the identifier/BareJid of the contact table to update
     * @param property the property name in the contact options
     * @param value the value of the contact options property if null, property will be removed
     */
    public static void updateContactProperty(Jid contactJid, String property, String value) {
        JSONObject options = getContactOptions(contactJid);
        try {
            if (value == null)
                options.remove(property);
            else
                options.put(property, value);
        }
        catch (JSONException e) {
            Timber.w("Contact property update failed: %s: %s", contactJid, property);
        }

        String[] args = {contactJid.toString()};
        contentValues.clear();
        contentValues.put(Contact.OPTIONS, options.toString());

        mDB.update(Contact.TABLE_NAME, contentValues, Contact.CONTACT_JID + "=?", args);
    }

    /**
     * Returns the contact options, saved via the <code>ConfigurationService</code>.
     *
     * @param contactJid the identifier/BareJid of the contact table to retrieve
     * @param property the property name in the contact options
     *
     * @return the value of the contact options property, saved via the <code>ConfigurationService</code>.
     */
    public static String getContactProperty(Jid contactJid, String property) {
        JSONObject options = getContactOptions(contactJid);
        try {
            return options.getString(property);
        }
        catch (JSONException e) {
            // Timber.w("ChatRoom property not found for: " + chatRoomId + ": " + property);
        }
        return null;
    }

    /**
     * Returns the options saved in <code>ConfigurationService</code> associated with the <code>Contact</code>.
     *
     * @param contactJid the identifier/BareJid of the contact table to update
     *
     * @return the contact options saved in <code>ConfigurationService</code>.
     */
    private static JSONObject getContactOptions(Jid contactJid) {
        // mDB is null when access during restoring process
        if (mDB == null)
            mDB = DatabaseBackend.getWritableDB();

        String[] columns = {Contact.OPTIONS};
        String[] args = {contactJid.asBareJid().toString()};

        Cursor cursor = mDB.query(Contact.TABLE_NAME, columns, Contact.CONTACT_JID + "=?", args,
                null, null, null);

        JSONObject options = new JSONObject();
        while (cursor.moveToNext()) {
            String value = cursor.getString(0);
            try {
                options = new JSONObject(value == null ? "" : value);
            }
            catch (JSONException e) {
                options = new JSONObject();
            }
        }
        cursor.close();
        return options;
    }

    /**
     * Saves a chat room through the <code>ConfigurationService</code>.
     *
     * @param protocolProvider the protocol provider to which the chat room belongs
     * @param oldChatRoomId the old identifier of the chat room
     * @param newChatRoomId the new identifier of the chat room  = newChatRoomName
     */
    public static void saveChatRoom(ProtocolProviderService protocolProvider, String oldChatRoomId, String newChatRoomId) {
        String[] columns = {ChatSession.SESSION_UUID};
        String accountUid = protocolProvider.getAccountID().getAccountUid();
        String[] args = {accountUid, oldChatRoomId};

        Cursor cursor = mDB.query(ChatSession.TABLE_NAME, columns, ChatSession.ACCOUNT_UID
                + "=? AND " + ChatSession.ENTITY_JID + "=?", args, null, null, null);

        contentValues.clear();
        if (cursor.getCount() > 0) {
            if (!oldChatRoomId.equals(newChatRoomId)) {
                cursor.moveToNext();
                args = new String[] {cursor.getString(0)};
                contentValues.put(ChatSession.ENTITY_JID, newChatRoomId);
                mDB.update(ChatSession.TABLE_NAME, contentValues, ChatSession.SESSION_UUID + "=?", args);
            }
        }
        else {
            String timeStamp = String.valueOf(System.currentTimeMillis());
            String sessionUuid = timeStamp + Math.abs(timeStamp.hashCode());
            String accountUuid = protocolProvider.getAccountID().getAccountUuid();
            String attributes = new JSONObject().toString();

            contentValues.put(ChatSession.SESSION_UUID, sessionUuid);
            contentValues.put(ChatSession.ACCOUNT_UUID, accountUuid);
            contentValues.put(ChatSession.ACCOUNT_UID, accountUid);
            contentValues.put(ChatSession.ENTITY_JID, newChatRoomId);
            contentValues.put(ChatSession.CREATED, timeStamp);
            contentValues.put(ChatSession.STATUS, ChatFragment.MSGTYPE_OMEMO);
            contentValues.put(ChatSession.MODE, ChatSession.MODE_MULTI);
            contentValues.put(ChatSession.ATTRIBUTES, attributes);

            mDB.insert(ChatSession.TABLE_NAME, null, contentValues);
        }
        cursor.close();
    }

    /**
     * Removes a chatRoom through the <code>ConfigurationService</code>.
     *
     * @param protocolProvider the protocol provider to which the chat room belongs
     * @param chatRoomId the identifier of the chat room to remove
     */
    public static void removeChatRoom(ProtocolProviderService protocolProvider, String chatRoomId) {
        String accountUid = protocolProvider.getAccountID().getAccountUid();
        String[] args = {accountUid, chatRoomId};

        mDB.delete(ChatSession.TABLE_NAME, ChatSession.ACCOUNT_UID + "=? AND "
                + ChatSession.ENTITY_JID + "=?", args);
    }

    /**
     * Updates the status of the chat room through the <code>ConfigurationService</code>.
     *
     * @param protocolProvider the protocol provider to which the chat room belongs
     * @param chatRoomId the identifier of the chat room to update
     * @param chatRoomStatus the new status of the chat room
     */
    public static void updateChatRoomStatus(ProtocolProviderService protocolProvider,
            String chatRoomId, String chatRoomStatus) {
        updateChatRoomProperty(protocolProvider, chatRoomId, ChatRoom.CHATROOM_LAST_STATUS, chatRoomStatus);
    }

    /**
     * Updates the value of a chat room property through the <code>ConfigurationService</code>.
     *
     * @param protocolProvider the protocol provider to which the chat room belongs
     * @param chatRoomId the identifier of the chat room to update
     * @param property the name of the property of the chat room
     * @param value the value of the property if null, property will be removed
     */
    public static void updateChatRoomProperty(ProtocolProviderService protocolProvider,
            String chatRoomId, String property, String value) {
        JSONObject attributes = getChatRoomAttributes(protocolProvider, chatRoomId);
        try {
            if (value == null)
                attributes.remove(property);
            else
                attributes.put(property, value);
        }
        catch (JSONException e) {
            Timber.w("ChatRoom property update failed: %s: %s", chatRoomId, property);
        }

        String accountUid = protocolProvider.getAccountID().getAccountUid();
        String[] args = {accountUid, chatRoomId};
        contentValues.clear();
        contentValues.put(ChatSession.ATTRIBUTES, attributes.toString());

        mDB.update(ChatSession.TABLE_NAME, contentValues, ChatSession.ACCOUNT_UID
                + "=? AND " + ChatSession.ENTITY_JID + "=?", args);
    }

    /**
     * Returns the chat room property, saved through the <code>ConfigurationService</code>.
     *
     * @param protocolProvider the protocol provider, to which the chat room belongs
     * @param chatRoomId the identifier of the chat room
     * @param property the property name, saved through the <code>ConfigurationService</code>.
     *
     * @return the value of the property, saved through the <code>ConfigurationService</code>.
     */
    public static String getChatRoomProperty(ProtocolProviderService protocolProvider,
            String chatRoomId, String property) {
        JSONObject attributes = getChatRoomAttributes(protocolProvider, chatRoomId);
        try {
            return attributes.getString(property);
        }
        catch (JSONException e) {
            // Timber.w("ChatRoom property not found for: " + chatRoomId + ": " + property);
        }
        return null;
    }

    /**
     * Returns the chat room prefix saved in <code>ConfigurationService</code> associated with the
     * <code>accountID</code> and <code>chatRoomID</code>.
     *
     * @param protocolProvider the protocol provider, to which the chat room belongs
     * @param chatRoomId the chat room id
     *
     * @return the chat room prefix saved in <code>ConfigurationService</code>.
     */
    private static JSONObject getChatRoomAttributes(ProtocolProviderService protocolProvider, String chatRoomId) {
        //mDB is null when access during restoring process
        if (mDB == null)
            mDB = DatabaseBackend.getWritableDB();

        String[] columns = {ChatSession.ATTRIBUTES};
        String accountUid = protocolProvider.getAccountID().getAccountUid();
        String[] args = {accountUid, chatRoomId};

        Cursor cursor = mDB.query(ChatSession.TABLE_NAME, columns, ChatSession.ACCOUNT_UID
                + "=? AND " + ChatSession.ENTITY_JID + "=?", args, null, null, null);

        JSONObject attributes = new JSONObject();
        while (cursor.moveToNext()) {
            String value = cursor.getString(0);
            try {
                attributes = new JSONObject(value == null ? "" : value);
            }
            catch (JSONException e) {
                attributes = new JSONObject();
            }
        }
        cursor.close();
        return attributes;
    }

    /**
     * Returns the chatRoom prefix saved in <code>ConfigurationService</code> associated with the
     * <code>accountID</code> and <code>chatRoomID</code>.
     * <p>
     * chatRoomPrefix is used as property to store encrypted password in DB. So need to start
     * with AccountUuid for it to handle properly and to auto-clean when the account is removed.
     *
     * @param protocolProvider the protocol provider, to which the chat room belongs
     * @param chatRoomID the chat room id (cmeng: can contain account serviceName e.g. example.org??)
     *
     * @return the chatRoom sessionUid saved in <code>ConfigurationService</code>.
     */
    public static String getChatRoomPrefix(ProtocolProviderService protocolProvider, String chatRoomID) {
        AccountID accountID = protocolProvider.getAccountID();
        MessageHistoryService mhs = MessageHistoryActivator.getMessageHistoryService();
        String sessionUuid = mhs.getSessionUuidByJid(accountID, chatRoomID);

        if (StringUtils.isEmpty(sessionUuid)) {
            Timber.w("Failed to get MUC prefix for chatRoom: %s", chatRoomID);
            return null;
        }

        return accountID.getAccountUuid() + ".muc_" + sessionUuid;
    }

    /**
     * Listens for changes of the properties.
     */
    private static class ConfigurationChangeListener implements PropertyChangeListener {
        public void propertyChange(PropertyChangeEvent evt) {
            // All properties we're interested in here are Strings.
            if (!(evt.getNewValue() instanceof String))
                return;

            String newValue = (String) evt.getNewValue();

            if (evt.getPropertyName().equals(pAutoStart)) {
                isAutoStartOnBoot = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals("gui.showOffline")) {
                isShowOffline = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals(pMessageDeliveryReceipt)) {
                isSendMessageDeliveryReceipt = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals(pTypingNotification)) {
                isSendChatStateNotifications = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals(pPresenceSubscribeAuto)) {
                isPresenceSubscribeAuto = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals(pLeaveChatRoomOnWindowClose)) {
                isLeaveChatRoomOnWindowCloseEnabled = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals(pMessageHistoryShown)) {
                isHistoryShown = Boolean.parseBoolean(newValue);
            }
            else if (evt.getPropertyName().equals(pChatHistorySize)) {
                chatHistorySize = Integer.parseInt(newValue);
            }
            else if (evt.getPropertyName().equals(pShowStatusChangedInChat)) {
                showStatusChangedInChat = Boolean.parseBoolean(newValue);
            }
        }
    }

    /**
     * Update EntityCaps when <DeliveryReceipt/> feature is enabled or disable
     *
     * @param isDeliveryReceiptEnable indicates whether Message Delivery Receipt feature is enable or disable
     */
    private static void updateDeliveryReceiptFeature(boolean isDeliveryReceiptEnable) {
        Collection<ProtocolProviderService> ppServices = AccountUtils.getRegisteredProviders();

        for (ProtocolProviderService pps : ppServices) {
            XMPPConnection connection = pps.getConnection();
            if (connection != null) {
                /* XEP-0184: Message Delivery Receipts - global option */
                ServiceDiscoveryManager discoveryManager = ServiceDiscoveryManager.getInstanceFor(connection);
                DeliveryReceiptManager deliveryReceiptManager = DeliveryReceiptManager.getInstanceFor(connection);

                if (isDeliveryReceiptEnable) {
                    discoveryManager.addFeature(DeliveryReceipt.NAMESPACE);
                    deliveryReceiptManager.setAutoReceiptMode(DeliveryReceiptManager.AutoReceiptMode.ifIsSubscribed);
                }
                else {
                    discoveryManager.removeFeature(DeliveryReceipt.NAMESPACE);
                    deliveryReceiptManager.setAutoReceiptMode(DeliveryReceiptManager.AutoReceiptMode.disabled);
                }
            }
        }
    }

    /**
     * Update EntityCaps when <ChatState/> feature is enabled or disable
     *
     * @param isChatStateEnable indicates whether ChatState feature is enable or disable
     */
    private static void updateChatStateCapsFeature(boolean isChatStateEnable) {
        Collection<ProtocolProviderService> ppServices = AccountUtils.getRegisteredProviders();
        for (ProtocolProviderService pps : ppServices) {
            XMPPConnection connection = pps.getConnection();
            if (connection != null) {
                ServiceDiscoveryManager discoveryManager = ServiceDiscoveryManager.getInstanceFor(connection);

                OperationSetContactCapabilitiesJabberImpl.setOperationSetChatStateFeatures(isChatStateEnable);
                // cmeng: not required for both?
                // MetaContactChatTransport.setChatStateSupport(isChatStateEnable);
                // ConferenceChatTransport.setChatStateSupport(isChatStateEnable);

                if (isChatStateEnable) {
                    discoveryManager.addFeature(ChatStateManager.NAMESPACE);
                }
                else {
                    discoveryManager.removeFeature(ChatStateManager.NAMESPACE);
                }
            }
        }
    }

    // ====================== Function use when aTalk app is not fully initialize e.g. init UI language =======================
    // Note: aTalkApp get initialize much earlier than ConfigurationUtils

    private static final SQLiteConfigurationStore sqlStore = new SQLiteConfigurationStore(aTalkApp.getInstance());

    /**
     * Direct fetching of the property from SQLiteConfigurationStore on system startup
     *
     * @param propertyName of the value to retrieve
     * @param defValue default value to use
     *
     * @return the retrieve value
     */
    public static String getProperty(String propertyName, String defValue) {
        Object objValue = sqlStore.getProperty(propertyName);
        return (objValue == null)
                ? defValue
                : objValue.toString();
    }
}