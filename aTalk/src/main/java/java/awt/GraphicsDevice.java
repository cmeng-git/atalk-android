package java.awt;

import org.atalk.impl.neomedia.device.ScreenDeviceImpl;

public abstract class GraphicsDevice {
    public abstract int getType();

    public abstract String getIDstring();

    public ScreenDeviceImpl getDefaultConfiguration() {
        return null;
    }

    public DisplayMode getDisplayMode() {
        return null;
    }
}
