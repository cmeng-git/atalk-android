package net.sf.fmj.media.rtp;

import java.awt.Component;
import java.util.Vector;

import javax.media.Control;
import javax.media.Format;
import javax.media.control.BufferControl;
import javax.media.format.AudioFormat;
import javax.media.format.VideoFormat;

/**
 * Android-compatible implementation of {@link BufferControl}.
 * Implements a <code>BufferControl</code> which enables the adjustment of the length of the
 * buffering performed by a <code>CachingPushBufferStream</code>.
 * Note: Standard FMJ implementation contains AWT Panel components which causes
 * {@link VerifyError} on Android ART.
 *
 */
public class BufferControlImpl implements BufferControl {
    private static final int AUDIO_DEFAULT_BUFFER = 250;
    private static final int AUDIO_DEFAULT_THRESHOLD = AUDIO_DEFAULT_BUFFER / 2;
    private static final int AUDIO_MAX_BUFFER = 4000;
    private static final int AUDIO_MAX_THRESHOLD = AUDIO_MAX_BUFFER / 2;
    private static final int NOT_SPECIFIED = 0x7fffffff;
    private static final int VIDEO_DEFAULT_BUFFER = 135;
    private static final int VIDEO_DEFAULT_THRESHOLD = 0;
    private static final int VIDEO_MAX_BUFFER = 4000;
    private static final int VIDEO_MAX_THRESHOLD = 0;

    /**
     * The length of the buffering to be performed by the owner of this instance.
     */
    private long currBuffer = DEFAULT_VALUE;
    private long currThreshold = DEFAULT_VALUE;
    private long defBuffer = NOT_SPECIFIED;
    private long defThreshold = NOT_SPECIFIED;
    private boolean inited = false;
    private long maxBuffer = NOT_SPECIFIED;
    private long maxThreshold = NOT_SPECIFIED;
    private final Vector<RTPSourceStream> sourcestreamlist = new Vector<RTPSourceStream>(1);

    /**
     * The indicator which determines whether threshold calculations are enabled.
     *
     * @see BufferControl#setEnabledThreshold(boolean)
     */
    boolean threshold_enabled = true;

    public BufferControlImpl() {
    }

    protected void addSourceStream(RTPSourceStream s) {
        sourcestreamlist.addElement(s);
        s.setBufferControl(this);
    }

    /**
     * Implements {@link BufferControl#getBufferLength()}. Gets the length in milliseconds of
     * the buffering performed by the owner of this instance.
     *
     * @return the length in milliseconds of the buffering performed by the owner of this
     * instance; {@link BufferControl#DEFAULT_VALUE} if it is up to the owner of this
     * instance to decide the length in milliseconds of the buffering to perform if any
     */
    public long getBufferLength() {
        return currBuffer;
    }

    /**
     * Implements {@link Control#getControlComponent()}. Gets the UI <code>Component</code>
     * representing this instance and exported by the owner of this instance. Returns
     * <code>null</code>.
     *
     * @return the UI <code>Component</code> representing this instance and exported by the
     * owner of this instance if such a <code>Component</code> is available; otherwise,
     * <code>null</code>
     */
    public Component getControlComponent() {
        return null;
    }

    /**
     * Implements {@link BufferControl#getEnabledThreshold()}. Gets the indicator which
     * determines whether threshold calculations are enabled.
     *
     * @return <code>true</code> if threshold calculations are enabled; otherwise, <code>false</code>
     */
    public boolean getEnabledThreshold() {
        return threshold_enabled;
    }

    /**
     * Implements {@link BufferControl#getMinimumThreshold()}. Gets the minimum threshold in
     * milliseconds for the buffering performed by the owner of this instance.
     *
     * @return the minimum threshold in milliseconds for the buffering performed by the
     * owner of this instance
     */
    public long getMinimumThreshold() {
        return currThreshold;
    }

    protected void initBufferControl(Format f) {
        if (f instanceof AudioFormat) {
            defBuffer = (defBuffer != NOT_SPECIFIED)
                    ? currBuffer : AUDIO_DEFAULT_BUFFER;
            defThreshold = (defThreshold != NOT_SPECIFIED)
                    ? currThreshold : AUDIO_DEFAULT_THRESHOLD;
            maxBuffer = (maxBuffer != NOT_SPECIFIED)
                    ? maxBuffer : AUDIO_MAX_BUFFER;
            maxThreshold = (maxThreshold != NOT_SPECIFIED)
                    ? maxThreshold : AUDIO_MAX_THRESHOLD;
            currBuffer = (currBuffer != NOT_SPECIFIED)
                    ? currBuffer : defBuffer;
            currThreshold = (currThreshold != NOT_SPECIFIED)
                    ? currThreshold : defThreshold;
        }
        else if (f instanceof VideoFormat) {
            defBuffer = (defBuffer != NOT_SPECIFIED)
                    ? currBuffer : VIDEO_DEFAULT_BUFFER;
            defThreshold = (defThreshold != NOT_SPECIFIED)
                    ? currThreshold : VIDEO_DEFAULT_THRESHOLD;
            maxBuffer = (maxBuffer != NOT_SPECIFIED)
                    ? maxBuffer : VIDEO_MAX_BUFFER;
            maxThreshold = (maxThreshold != NOT_SPECIFIED)
                    ? maxThreshold : VIDEO_MAX_THRESHOLD;
            currBuffer = (currBuffer != NOT_SPECIFIED)
                    ? currBuffer : defBuffer;
            currThreshold = (currThreshold != NOT_SPECIFIED)
                    ? currThreshold : defThreshold;
        }
        if (currBuffer == MAX_VALUE)
            currBuffer = maxBuffer;
        if (currBuffer == DEFAULT_VALUE)
            currBuffer = defBuffer;
        if (currThreshold == MAX_VALUE)
            currThreshold = maxThreshold;
        if (currThreshold == DEFAULT_VALUE)
            currThreshold = defThreshold;
        inited = true;
    }

    protected void removeSourceStream(RTPSourceStream s) {
        sourcestreamlist.removeElement(s);
    }

    /**
     * Implements {@link BufferControl#setBufferLength(long)}. Sets the length in milliseconds
     * of the buffering to be performed by the owner of this instance and returns the value
     * actually in effect after attempting to set it to the specified value.
     *
     * @param time the length in milliseconds of the buffering to be performed by the owner of this
     * instance
     *
     * @return the length in milliseconds of the buffering performed by the owner of this
     * instance that is actually in effect after the attempt to set it to the specified
     * <code>time</code>
     */
    public long setBufferLength(long time) {
        if (!inited) {
            currBuffer = time;
            return time;
        }
        if (time == DEFAULT_VALUE)
            time = defBuffer;
        if (time == MAX_VALUE)
            time = maxBuffer;
        if (time < currThreshold)
            return currBuffer;
        if (time >= maxBuffer)
            currBuffer = maxBuffer;
        else if (time <= 0L || time == defBuffer)
            currBuffer = defBuffer;
        else
            currBuffer = time;
        for (int i = 0; i < sourcestreamlist.size(); i++)
            sourcestreamlist.elementAt(i).updateBuffer(currBuffer);

        return currBuffer;
    }

    /**
     * Implements {@link BufferControl#setEnabledThreshold(boolean)}. Sets the indicator which
     * determines whether threshold calculations are enabled.
     *
     * @param enabledThreshold <code>true</code> if threshold calculations are to be enabled; otherwise,
     * <code>false</code>
     */
    public void setEnabledThreshold(boolean enabledThreshold) {
        threshold_enabled = enabledThreshold;
    }

    /**
     * Implements {@link BufferControl#setMinimumThreshold(long)}. Sets the minimum
     * threshold in milliseconds for the buffering to be performed by the owner of this
     * instance and returns the value actually in effect after attempting to set it to the
     * specified value.
     *
     * @param minThreshold the minimum threshold in milliseconds for the buffering to be performed by the
     * owner of this instance
     *
     * @return the minimum threshold in milliseconds for the buffering performed by the
     * owner of this instance that is actually in effect after the attempt to set it to the
     * specified <code>minimumThreshold</code>
     */
    public long setMinimumThreshold(long minThreshold) {
        if (!inited) {
            currThreshold = minThreshold;
            return minThreshold;
        }
        if (minThreshold == DEFAULT_VALUE)
            minThreshold = defThreshold;
        if (minThreshold == MAX_VALUE)
            minThreshold = maxThreshold;
        if (minThreshold > currBuffer)
            return currThreshold;
        if (minThreshold >= maxThreshold)
            currThreshold = maxThreshold;
        else if (minThreshold == defThreshold)
            currThreshold = defThreshold;
        else
            currThreshold = minThreshold;
        if (minThreshold < 0L)
            currThreshold = 0L;
        for (int i = 0; i < sourcestreamlist.size(); i++)
            sourcestreamlist.elementAt(i).updateThreshold(currThreshold);

        return currThreshold;
    }
}
