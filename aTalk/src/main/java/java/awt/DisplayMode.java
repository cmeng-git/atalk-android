package java.awt;

public final class DisplayMode {
    private final Dimension size;
    private final int bitDepth;
    private final int refreshRate;

    public DisplayMode(int paramInt1, int paramInt2, int paramInt3, int paramInt4) {
        size = new Dimension(paramInt1, paramInt2);
        bitDepth = paramInt3;
        refreshRate = paramInt4;
    }

    public int getHeight() {
        return size.height;
    }

    public int getWidth() {
        return size.width;
    }

    public int getBitDepth() {
        return bitDepth;
    }

    public int getRefreshRate() {
        return refreshRate;
    }

    public boolean equals(DisplayMode paramDisplayMode) {
        if (paramDisplayMode == null)
            return false;
        return ((getHeight() == paramDisplayMode.getHeight()) && (getWidth() == paramDisplayMode.getWidth())
                && (getBitDepth() == paramDisplayMode.getBitDepth()) && (getRefreshRate() == paramDisplayMode.getRefreshRate()));
    }

    public boolean equals(Object paramObject) {
        if (paramObject instanceof DisplayMode)
            return equals((DisplayMode) paramObject);
        return false;
    }

    public int hashCode() {
        return (getWidth() + getHeight() + getBitDepth() * 7 + getRefreshRate() * 13);
    }
}