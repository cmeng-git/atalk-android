package java.awt.event;

public abstract interface ComponentListener {
    void componentResized(ComponentEvent paramComponentEvent);

    void componentMoved(ComponentEvent paramComponentEvent);

    void componentShown(ComponentEvent paramComponentEvent);

    void componentHidden(ComponentEvent paramComponentEvent);
}
