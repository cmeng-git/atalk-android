/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package org.atalk.impl.neomedia.device;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;

import java.io.FileNotFoundException;
import java.io.InputStream;

import javax.media.format.AudioFormat;

import net.java.sip.communicator.plugin.notificationwiring.SoundProperties;

import org.atalk.android.aTalkApp;

import timber.log.Timber;

/**
 * Utils that obtain audio resource input stream and its format.
 *
 * @author Damian Minkov
 * @author Eng Chong Meng
 */
public class AudioStreamUtils {
    /**
     * Obtains an audio input stream from the URL provided.
     *
     * @param uri a valid url to a sound resource.
     *
     * @return the input stream to audio data.
     */
    public static InputStream getAudioInputStream(String uri) {
        InputStream audioStream = null;
        try {
            Context context = aTalkApp.getInstance();
            Uri resUri = Uri.parse(getResourceUri(context, uri));
            audioStream = context.getContentResolver().openInputStream(resUri);
        }
        catch (FileNotFoundException t) {
            Timber.e(t, "Error opening file: %s", uri);
        }
        return audioStream;
    }

    @NonNull
    public static String getResourceUri(Context context, String url) {
        if (url == null)
            return "";

        // Android resources don't use file extensions, remove if there is one.
        int lastPathSeparator = url.lastIndexOf('/');
        int extensionStartIx;
        String resourceUri;

        if ((lastPathSeparator > -1)
                && ((extensionStartIx = url.lastIndexOf('.')) > lastPathSeparator))
            resourceUri = url.substring(0, extensionStartIx);
        else
            resourceUri = url;

        // Must convert to proper androidResource for content access to aTalk raw/*.wav
        if (resourceUri.startsWith(SoundProperties.ATALK_RESOURCE)) {
            resourceUri = "android.resource://" + context.getPackageName() + "/"
                    + resourceUri.substring(SoundProperties.ATALK_RESOURCE.length());
        }
        else if (resourceUri.matches("\\d+")) {
            resourceUri = "android.resource://" + context.getPackageName() + "/" + resourceUri;
        }
        return resourceUri;
    }

    /**
     * Returns the audio format for the WAV <code>InputStream</code>. Or null if format cannot be obtained.
     *
     * @param audioInputStream the input stream.
     *
     * @return the format of the audio stream.
     */
    public static AudioFormat getFormat(InputStream audioInputStream) {
        WaveHeader waveHeader = new WaveHeader(audioInputStream);
        return new AudioFormat(AudioFormat.LINEAR,
                waveHeader.getSampleRate(), waveHeader.getBitsPerSample(), waveHeader.getChannels());
    }
}
