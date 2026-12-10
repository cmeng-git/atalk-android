package java.awt;

public abstract class GraphicsEnvironment {

    public static GraphicsEnvironment getLocalGraphicsEnvironment() {
        return null;
    }

    public boolean isHeadlessInstance() {
        return false;
    }

    public GraphicsDevice[] getScreenDevices() {
        return null;
    }
}