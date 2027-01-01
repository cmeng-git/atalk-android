/*
 * Jitsi, the OpenSource Java VoIP and Instant Messaging client.
 *
 * Distributable under LGPL license. See terms of license at gnu.org.
 */
package org.atalk.impl.neomedia.codec.audio.ilbc;

import java.util.ArrayList;
import java.util.List;

import javax.media.Buffer;
import javax.media.Codec;
import javax.media.Format;
import javax.media.format.AudioFormat;

import org.atalk.impl.neomedia.codec.AbstractCodec2;
import org.atalk.service.neomedia.codec.Constants;

/**
 * Implements an iLBC decoder and RTP depacketizer as a {@link Codec}.
 *
 * @author Damian Minkov
 * @author Lyubomir Marinov
 * @author Eng Chong Meng
 */
public class JavaDecoder extends AbstractCodec2 {
    /**
     * The <code>ilbc_decoder</code> adapted to <code>Codec</code> by this instance.
     */
    private ilbc_decoder dec;

    /**
     * The input length in bytes with which {@link #dec} has been initialized.
     */
    private int inputLength;

    /**
     * List of offsets for a "more than one" iLBC frame per RTP packet.
     */
    private final List<Integer> offsets = new ArrayList<>();

    /**
     * Initializes a new iLBC <code>JavaDecoder</code> instance.
     */
    public JavaDecoder() {
        super("iLBC Decoder", AudioFormat.class,
                new Format[] {new AudioFormat(AudioFormat.LINEAR)});

        inputFormats = new Format[] {new AudioFormat(Constants.ILBC_RTP, 8000, 16, 1,
                Format.NOT_SPECIFIED /* endian */, Format.NOT_SPECIFIED /* signed */)};

        addControl(new com.sun.media.controls.SilenceSuppressionAdapter(this, false, false));
    }

    /**
     * Implements {@link AbstractCodec2#doClose()}.
     *
     * @see AbstractCodec2#doClose()
     */
    @Override
    protected void doClose() {
        dec = null;
        inputLength = 0;
    }

    /**
     * Implements {@link AbstractCodec2#doOpen()}.
     *
     * @see AbstractCodec2#doOpen()
     */
    @Override
    protected void doOpen() {
    }

    /**
     * Implements {@link AbstractCodec2#doProcess(Buffer, Buffer)}.
     *
     * @param inputBuffer
     * @param outputBuffer
     *
     * @return
     *
     * @see AbstractCodec2#doProcess(Buffer, Buffer)
     */
    @Override
    protected int doProcess(Buffer inputBuffer, Buffer outputBuffer) {
        byte[] input = (byte[]) inputBuffer.getData();
        int inputLength = inputBuffer.getLength();

        if (offsets.size() == 0 && inputLength > ilbc_constants.NO_OF_BYTES_20MS && inputLength != ilbc_constants.NO_OF_BYTES_30MS) {
            int nb = 0;
            int len = 0;

            if ((inputLength % ilbc_constants.NO_OF_BYTES_20MS) == 0) {
                nb = (inputLength % ilbc_constants.NO_OF_BYTES_20MS);
                len = ilbc_constants.NO_OF_BYTES_20MS;
            }
            else if ((inputLength % ilbc_constants.NO_OF_BYTES_30MS) == 0) {
                nb = (inputLength % ilbc_constants.NO_OF_BYTES_30MS);
                len = ilbc_constants.NO_OF_BYTES_30MS;
            }

            if (this.inputLength != len)
                initDec(len);

            for (int i = 0; i < nb; i++) {
                offsets.add(inputLength + (i * len));
            }
        }
        else if (this.inputLength != inputLength)
            initDec(inputLength);

        int outputLength = dec.ULP_inst.blockl * 2;
        byte[] output = validateByteArraySize(outputBuffer, outputLength, false);
        int outputOffset = 0;

        int offsetToAdd = 0;

        if (offsets.size() > 0)
            offsetToAdd = offsets.remove(0);

        dec.decode(output, outputOffset, input, inputBuffer.getOffset() + offsetToAdd, (short) 1);

        updateOutput(outputBuffer, getOutputFormat(), outputLength, outputOffset);
        int flags = BUFFER_PROCESSED_OK;

        if (offsets.size() > 0)
            flags |= INPUT_BUFFER_NOT_CONSUMED;

        return flags;
    }

    @Override
    protected Format[] getMatchingOutputFormats(Format inputFormat) {
        AudioFormat inputAudioFormat = (AudioFormat) inputFormat;

        return new AudioFormat[] {new AudioFormat(AudioFormat.LINEAR,
                inputAudioFormat.getSampleRate(), 16, 1, AudioFormat.LITTLE_ENDIAN, AudioFormat.SIGNED)};
    }

    /**
     * Initializes {@link #dec} so that it processes a specific number of bytes as input.
     *
     * @param inputLength the number of bytes of input to be processed by {@link #dec}
     */
    private void initDec(int inputLength) {
        int mode;

        switch (inputLength) {
        case ilbc_constants.NO_OF_BYTES_20MS:
            mode = 20;
            break;
        case ilbc_constants.NO_OF_BYTES_30MS:
            mode = 30;
            break;
        default:
            throw new IllegalArgumentException("inputLength");
        }

        dec = new ilbc_decoder(mode, 1);
        this.inputLength = inputLength;
    }
}
