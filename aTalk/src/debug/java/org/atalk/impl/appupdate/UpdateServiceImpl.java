/*
 * aTalk, android VoIP and Instant Messaging client
 * Copyright 2014 Eng Chong Meng
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.atalk.impl.appupdate;

import static org.atalk.impl.appstray.NotificationPopupHandler.getPendingIntentFlag;

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageInstaller.Session;
import android.content.pm.PackageInstaller.SessionParams;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;
import androidx.documentfile.provider.DocumentFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.java.sip.communicator.service.update.UpdateService;

import org.atalk.android.BuildConfig;
import org.atalk.android.R;
import org.atalk.android.aTalkApp;
import org.atalk.android.gui.aTalk;
import org.atalk.android.gui.dialogs.CustomDialogWv;
import org.atalk.android.gui.dialogs.DialogActivity;
import org.atalk.impl.appversion.VersionActivator;
import org.atalk.persistance.FileBackend;
import org.atalk.persistance.FilePathHelper;
import org.atalk.service.version.VersionService;

import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.NotNull;

import timber.log.Timber;

/**
 * aTalk update service implementation. It checks for an update and schedules .apk download using <code>DownloadManager</code>.
 * It is only activated for the debug version. Android initials the auto-update from PlayStore for release version.
 *
 * @author Eng Chong Meng
 */
public class UpdateServiceImpl implements UpdateService {
    // Default update link; path is case-sensitive.
    private static final String updateLink =
            "https://raw.githubusercontent.com/cmeng-git/atalk-android/master/aTalk/release/version.properties";

    // filename is case-sensitive
    private static final String fileNameApk = String.format("aTalk-%s-%s.apk", BuildConfig.FLAVOR, BuildConfig.BUILD_TYPE);

    // github apk is in the release directory; for apk download
    private static final String urlApk = "https://github.com/cmeng-git/atalk-android/releases/download/%s/";

    // New changes info is extracted from changeLog
    private static final String changeLog
            = "https://raw.githubusercontent.com/cmeng-git/atalk-android/master/aTalk/src/main/res/xml/changelog_master.xml";

    /**
     * Apk mime type constant.
     */
    private static final String APK_MIME_TYPE = "application/vnd.android.package-archive";

    private static final VersionService versionService = VersionActivator.getVersionService();

    /**
     * The download link for the installed application
     */
    private String downloadLink = null;

    /**
     * Current installed version string / version Code
     */
    private String currentVersion;
    private long currentVersionCode;

    /**
     * The latest version string / version code
     */
    private String latestVersion;
    private long latestVersionCode;
    private boolean mIsLatest = false;

    /* DownloadManager Broadcast Receiver Handler */
    private DownloadReceiver downloadReceiver = null;
    private HttpURLConnection mHttpConnection;

    /**
     * <code>SharedPreferences</code> used to store download ids.
     */
    private SharedPreferences store;

    /**
     * Name of <code>SharedPreferences</code> entry used to store old download ids. Ids are stored in
     * single string separated by ",".
     */
    private static final String ENTRY_NAME = "apk_ids";

    /**
     * Checks for updates and notify user of any new version, and take necessary action.
     */
    @Override
    public void checkForUpdates() {
        // cmeng: reverse the logic to !isLatestVersion() for testing
        mIsLatest = isLatestVersion();
        Timber.i("Is latest: %s\nCurrent version: %s\nLatest version: %s\nDownload link: %s",
                mIsLatest, currentVersion, latestVersion, downloadLink);

        if ((downloadLink != null)) {
            if (!mIsLatest) {
                if (checkLastDLFileForAction() < DownloadManager.ERROR_UNKNOWN)
                    return;
                // currentVersion = "5.2.2";

                Context context = aTalkApp.getInstance();
                String title = context.getString(R.string.update_install_update);
                String message = context.getString(R.string.update_update_available, latestVersion,
                        String.valueOf(latestVersionCode), fileNameApk, currentVersion, String.valueOf(currentVersionCode));
                String btnText = context.getString(R.string.update_download);

                String historyText = "&#9210; No change";
                if (isValidateLink(changeLog)) {
                    try {
                        InputStream inputStream = mHttpConnection.getInputStream();
                        String releaseNotes = IOUtils.toString(inputStream, StandardCharsets.UTF_8);

                        // Pattern pattern = Pattern.compile("(Project aTalk.+?Author:.+?)Version:\\s+" + currentVersion, Pattern.DOTALL);
                        Pattern pattern = Pattern.compile("<changelog>.+?(<release version.+?)<release version=\"" + currentVersion, Pattern.DOTALL);
                        Matcher matcher = pattern.matcher(releaseNotes);
                        if (matcher.find()) {
                            historyText = matcher.group(1);
                            if (historyText != null) {
                                historyText = historyText
                                        .replace("<release", "<b>Release")
                                        .replaceAll("versioncode.+?\">", "</b>")
                                        .replace("<change", "&#9210; <change")
                                        .replace("\n", "<br />");
                            }
                        }
                    }
                    catch (IOException e) {
                        Timber.d("Invalid changeLog link: %s", e.getMessage());
                        return;
                    }
                }

                Bundle args = new Bundle();
                args.putString(CustomDialogWv.ARG_MESSAGE, message);
                args.putString(CustomDialogWv.ARG_HISTORY, historyText);

                DialogActivity.showCustomDialog(aTalkApp.getInstance(), title, CustomDialogWv.class.getName(),
                        args, btnText, new DialogActivity.DialogListener() {
                            @Override
                            public boolean onConfirmClicked(DialogActivity dialog) {
                                downloadApk();
                                return true;
                            }

                            @Override
                            public void onDialogCancelled(@NotNull DialogActivity dialog) {
                            }
                        }, null);
            }
            else {
                // Notify that running version is up to date
                DialogActivity.showConfirmDialog(aTalkApp.getInstance(),
                        R.string.update_new_version_none,
                        R.string.update_up_to_date,
                        R.string.update_download,
                        new DialogActivity.DialogListener() {
                            @Override
                            public boolean onConfirmClicked(DialogActivity dialog) {
                                if (aTalk.hasWriteStoragePermission(aTalk.getInstance(), true)) {
                                    if (checkLastDLFileForAction() >= DownloadManager.ERROR_UNKNOWN) {
                                        downloadApk();
                                    }
                                }
                                return true;
                            }

                            @Override
                            public void onDialogCancelled(@NotNull DialogActivity dialog) {
                            }
                        }, currentVersion, currentVersionCode, latestVersion, latestVersionCode
                );
            }
        }
        else {
            aTalkApp.showToastMessage(R.string.update_new_version_none);
        }
    }

    /**
     * Check for any existing downloaded file and take appropriate action;
     *
     * @return Last DownloadManager status; default to DownloadManager.ERROR_UNKNOWN if status unknown
     */
    private int checkLastDLFileForAction() {
        // Check old or scheduled downloads
        int lastJobStatus = DownloadManager.ERROR_UNKNOWN;

        List<Long> previousDownloads = getOldDownloads();
        if (!previousDownloads.isEmpty()) {
            long lastDownload = previousDownloads.get(previousDownloads.size() - 1);
            int[] status = checkDownloadStatus(lastDownload);

            lastJobStatus = status[0];
            int reason = status[1];
            if (lastJobStatus == DownloadManager.STATUS_SUCCESSFUL) {
                DownloadManager downloadManager = aTalkApp.getDownloadManager();
                Uri fileUri = downloadManager.getUriForDownloadedFile(lastDownload);

                // Ask the user if he wants to install the valid apk when found
                if (isValidApkVersion(fileUri, latestVersionCode)) {
                    askInstallDownloadedApk(fileUri);
                }
            }
            else if (lastJobStatus != DownloadManager.STATUS_FAILED) {
                // Download is in progress or scheduled for retry
                DialogActivity.showDialog(aTalkApp.getInstance(),
                        R.string.update_in_progress,
                        R.string.update_download_in_progress);
            }
            else {
                // Download id return failed status, remove failed id and retry
                removeOldDownloads();
                DialogActivity.showDialog(aTalkApp.getInstance(),
                        R.string.update_install_update, R.string.update_download_failed, reason);
            }
        }
        return lastJobStatus;
    }

    /**
     * Asks the user whether to install downloaded .apk.
     *
     * @param fileUri download file uri of the apk to install.
     */
    private void askInstallDownloadedApk(Uri fileUri) {
        DialogActivity.showConfirmDialog(aTalkApp.getInstance(),
                R.string.update_download_completed,
                R.string.update_download_ready,
                mIsLatest ? R.string.update_reInstall : R.string.update_install,
                new DialogActivity.DialogListener() {
                    @Override
                    public boolean onConfirmClicked(DialogActivity dialog) {
                        // Not working!
                        // return installPackage(aTalkApp.getInstance(), fileUri);

                        // Need REQUEST_INSTALL_PACKAGES in manifest; Intent.ACTION_VIEW works for both
                        Intent intent;
                        intent = new Intent();
                        intent.setAction(Intent.ACTION_INSTALL_PACKAGE);
                        intent.setDataAndType(fileUri, APK_MIME_TYPE);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        aTalkApp.getInstance().startActivity(intent);
                        return true;
                    }

                    @Override
                    public void onDialogCancelled(@NotNull DialogActivity dialog) {
                    }
                }, latestVersion);
    }

    public static boolean installPackage(Context context, Uri fileUri) {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        SessionParams params = new SessionParams(SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());

        try (InputStream apkStream = context.getContentResolver().openInputStream(fileUri)) {
            if (apkStream == null) return false;

            DocumentFile docFile = DocumentFile.fromSingleUri(context, fileUri);
            long length = (docFile != null) ? docFile.length() : -1;
            params.setSize(length);

            int mSessionId = installer.createSession(params);
            Session session = installer.openSession(mSessionId);

            // Copy the contents of apkStream to sessionStream
            try (OutputStream sessionStream = session.openWrite("installApk", 0, length)) {
                byte[] buffer = new byte[65536];
                int bytesRead;
                while ((bytesRead = apkStream.read(buffer)) != -1) {
                    sessionStream.write(buffer, 0, bytesRead);
                }
                session.fsync(sessionStream);
                apkStream.close();
            }

            installer.registerSessionCallback(new PackageInstaller.SessionCallback() {
                @Override
                public void onCreated(int sessionId) {
                    // Timber.d("Package installer created: %s", sessionId);
                    PackageInstaller.SessionInfo sessionInfo = installer.getSessionInfo(sessionId);
                    Timber.d("Package installer created: (%s) %s", sessionId, sessionInfo.getSize());
                }

                @Override
                public void onBadgingChanged(int sessionId) {
                    Timber.d("Package installation badging: %s", sessionId);
                }

                @Override
                public void onActiveChanged(int sessionId, boolean active) {
                    Timber.d("Package installation active: (%s) %s", sessionId, active);
                }

                @Override
                public void onProgressChanged(int sessionId, float progress) {
                    Timber.d("Package installation progress: (%s) %s", sessionId, progress);
                }

                @Override
                public void onFinished(int sessionId, boolean success) {
                    Timber.d("Package installation completed: (%s) %s", sessionId, success);
                    if (sessionId == mSessionId) {
                        if (success) {
                            Timber.d("Package installation successful!");
                        }
                        else {
                            Timber.d("Package installation failed!");
                        }
                    }
                }
            });

            Intent intent = new Intent(context, InstallReceiver.class);
            // Intent intent = new Intent("android.intent.action.MAIN");
            PendingIntent statusReceiver = PendingIntent.getBroadcast(context, mSessionId, intent,
                    getPendingIntentFlag(false, true));
            session.commit(statusReceiver.getIntentSender());
            // session.close();

        }
        catch (IOException e) {
            Timber.w("Package installation: %s", e.getMessage());
        }
        return true;
    }

    public static class InstallReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            int result = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            String packageName = context.getPackageName();
            Timber.d("Package Installer Callback: result= %s, packageName = %s", result, packageName);

            switch (result) {
            case PackageInstaller.STATUS_PENDING_USER_ACTION:
                // this should not happen in M, but will happen in L and L-MR1
                Intent confirmationIntent = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent.class);
                if (confirmationIntent != null) {
                    confirmationIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(confirmationIntent);
                }
                break;

            case PackageInstaller.STATUS_SUCCESS:
                Timber.d("Package %s installation complete", packageName);
                new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100).startTone(ToneGenerator.TONE_PROP_ACK);
                break;

            default:
                String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                Timber.e("Package Installer received Status:(%s) %s", result, msg);
            }
        }
    }

    /**
     * Queries the <code>DownloadManager</code> for the status of download job identified by given <code>id</code>.
     *
     * @param id download identifier which status will be returned.
     *
     * @return download status of the job identified by given id. If given job is not found
     * {@link DownloadManager#STATUS_FAILED} will be returned.
     */
    @SuppressLint("Range")
    private int[] checkDownloadStatus(long id) {
        DownloadManager downloadManager = aTalkApp.getDownloadManager();
        DownloadManager.Query query = new DownloadManager.Query();
        query.setFilterById(id);
        int[] status = new int[2];

        try (Cursor cursor = downloadManager.query(query)) {
            if (!cursor.moveToFirst()) {
                status[0] = DownloadManager.STATUS_FAILED;
                status[1] = DownloadManager.ERROR_INSUFFICIENT_SPACE;

                List<Long> downloadIds = new ArrayList<>();
                try (Cursor cursor1 = downloadManager.query(new DownloadManager.Query())) {
                    if (cursor1 != null) {
                        // Find the column index for the unique download ID
                        int idColumnIndex = cursor1.getColumnIndex(DownloadManager.COLUMN_ID);

                        // Iterate through the results and collect the IDs
                        while (cursor1.moveToNext()) {
                            long downloadId = cursor1.getLong(idColumnIndex);
                            downloadIds.add(downloadId);
                        }
                        Timber.e("Failed Id: %s; %s", id, downloadIds);
                    }
                } catch (Exception e) {
                    Timber.e("Check Download Status: %s", e.getMessage());
                }
            }
            else {
                int statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
                int reasonIndex = cursor.getColumnIndex(DownloadManager.COLUMN_REASON);
                status[0] = cursor.getInt(statusIndex);
                status[1] = cursor.getInt(reasonIndex);
            }
            return status;
        }
    }

    /**
     * Schedules .apk download.
     */
    private void downloadApk() {
        Uri uri = Uri.parse(downloadLink);
        String fileName = uri.getLastPathSegment();

        if (downloadReceiver == null) {
            downloadReceiver = new DownloadReceiver();
            ContextCompat.registerReceiver(aTalkApp.getInstance(), downloadReceiver,
                    new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED);
        }

        DownloadManager.Request request = new DownloadManager.Request(uri);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setMimeType(APK_MIME_TYPE);
        File dnFile = new File(FileBackend.getaTalkStore(FileBackend.TMP, true), fileName);
        request.setDestinationUri(Uri.fromFile(dnFile));

        DownloadManager downloadManager = aTalkApp.getDownloadManager();
        long jobId = downloadManager.enqueue(request);
        rememberDownloadId(jobId);
    }

    private class DownloadReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (checkLastDLFileForAction() < DownloadManager.ERROR_UNKNOWN)
                return;

            // unregistered downloadReceiver
            if (downloadReceiver != null) {
                aTalkApp.getInstance().unregisterReceiver(downloadReceiver);
                downloadReceiver = null;
            }
        }
    }

    private SharedPreferences getStore() {
        if (store == null) {
            store = aTalkApp.getInstance().getSharedPreferences("store", Context.MODE_PRIVATE);
        }
        return store;
    }

    private void rememberDownloadId(long id) {
        SharedPreferences store = getStore();
        String storeStr = store.getString(ENTRY_NAME, "");
        storeStr += id + ",";
        store.edit().putString(ENTRY_NAME, storeStr).apply();
    }

    private List<Long> getOldDownloads() {
        String storeStr = getStore().getString(ENTRY_NAME, "");
        String[] idStrs = storeStr.split(",");
        List<Long> apkIds = new ArrayList<>(idStrs.length);
        for (String idStr : idStrs) {
            try {
                if (!idStr.isEmpty())
                    apkIds.add(Long.parseLong(idStr));
            }
            catch (NumberFormatException e) {
                Timber.e("Error parsing apk id for string: %s [%s]", idStr, storeStr);
            }
        }
        return apkIds;
    }

    /**
     * Removes old downloads.
     */
    void removeOldDownloads() {
        List<Long> apkIds = getOldDownloads();
        DownloadManager downloadManager = aTalkApp.getDownloadManager();
        for (long id : apkIds) {
            Timber.d("Removing .apk for id %s", id);
            downloadManager.remove(id);
        }
        getStore().edit().remove(ENTRY_NAME).apply();
    }

    /**
     * Validate the downloaded apk file for correct versionCode and its apk name
     *
     * @param fileUri apk Uri
     * @param versionCode use the given versionCode to check against the apk versionCode
     *
     * @return true if apkFile has the specified versionCode
     */
    private boolean isValidApkVersion(Uri fileUri, long versionCode) {
        // Default to valid as getPackageArchiveInfo() always return null; but sometimes OK
        boolean isValid = true;
        File apkFile = new File(FilePathHelper.getFilePath(aTalkApp.getInstance(), fileUri));

        if (apkFile.exists()) {
            // Get downloaded apk actual versionCode and check its versionCode validity
            PackageManager pm = aTalkApp.getInstance().getPackageManager();
            PackageInfo pckgInfo = pm.getPackageArchiveInfo(apkFile.getAbsolutePath(), 0);

            if (pckgInfo != null) {
                long apkVersionCode;
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P)
                    apkVersionCode = pckgInfo.versionCode;
                else
                    apkVersionCode = pckgInfo.getLongVersionCode();

                isValid = (versionCode == apkVersionCode);
                if (!isValid) {
                    aTalkApp.showToastMessage(R.string.update_version_invalid, apkVersionCode, versionCode);
                    Timber.d("Downloaded apk actual version code: %s (%s)", apkVersionCode, versionCode);
                }
            }
        }
        return isValid;
    }

    /**
     * Gets the latest available (software) version online.
     *
     * @return the latest (software) version
     */
    @Override
    public String getLatestVersion() {
        return latestVersion;
    }

    /**
     * Determines whether we are currently running the latest version.
     *
     * @return <code>true</code> if current running application is the latest version; otherwise, <code>false</code>
     */
    @Override
    public boolean isLatestVersion() {
        currentVersion = versionService.getCurrentVersionName();
        currentVersionCode = versionService.getCurrentVersionCode();

        try {
            if (isValidateLink(updateLink)) {
                InputStream inputStream = mHttpConnection.getInputStream();
                Properties mProperties = new Properties();
                mProperties.load(inputStream);
                inputStream.close();

                latestVersion = mProperties.getProperty("last_version");
                latestVersionCode = Long.parseLong(mProperties.getProperty("last_version_code"));

                downloadLink = urlApk.replace("%s", latestVersion) + fileNameApk;
                if (isValidateLink(downloadLink)) {
                    // return true if current running application is already the latest
                    return (currentVersionCode >= latestVersionCode);
                }
                // No apk found for update
                else {
                    downloadLink = null;
                }
            }
        }
        catch (IOException e) {
            Timber.w("Could not retrieve version.properties for checking: %s", e.getMessage());
        }
        // return true if all failed to force update.
        return true;
    }

    /**
     * Check if the given link is accessible.
     *
     * @param link the link to check
     *
     * @return true if link is accessible
     */
    private boolean isValidateLink(String link) {
        try {
            URL mUrl = new URL(link);
            mHttpConnection = (HttpURLConnection) mUrl.openConnection();
            mHttpConnection.setRequestMethod("GET");
            mHttpConnection.setRequestProperty("Content-length", "0");
            mHttpConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.11 (KHTML, like Gecko) Chrome/23.0.1271.95 Safari/537.11");
            mHttpConnection.setUseCaches(false);
            mHttpConnection.setAllowUserInteraction(false);
            mHttpConnection.setConnectTimeout(100000);
            mHttpConnection.setReadTimeout(100000);

            mHttpConnection.connect();
            int responseCode = mHttpConnection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                return true;
            }
        }
        catch (IOException e) {
            Timber.d("Invalid url: %s", e.getMessage());
            return false;
        }
        return false;
    }
}
