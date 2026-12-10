package java.awt;

import android.graphics.Color;

import java.awt.event.ComponentListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.Serializable;
import java.security.AccessControlContext;
import java.security.AccessController;

public class Component implements Serializable {
    private static final Dimension DEFAULT_MAX_SIZE = new Dimension(Short.MAX_VALUE, Short.MAX_VALUE);
    /**
     * The x position of the component in the parent's coordinate system.
     */
    int x;

    /**
     * The y position of the component in the parent's coordinate system.
     */
    int y;

    /**
     * The width of the component.
     */
    int width;

    /**
     * The height of the component.
     */
    int height;

    int prefWidth;
    int prefHeight;

    boolean prefSizeIsSet = true;

    private static final int DEFAULT_OPERATION = 3;

    /**
     * The locking object for AWT component-tree and layout operations.
     *
     * @see #getTreeLock
     */
    static final Object LOCK = new AWTTreeLock();

    public AccessControlContext getAcc() {
        return acc;
    }

    public void setAcc(AccessControlContext acc) {
        this.acc = acc;
    }

    static class AWTTreeLock {
    }

    /*
     * The component's AccessControlContext.
     */
    private transient volatile AccessControlContext acc = AccessController.getContext();

    /**
     * Minimum size.
     * (This field perhaps should have been transient).
     *
     * @serial
     */
    Dimension minSize;

    /**
     * Whether or not setMinimumSize has been invoked with a non-null value.
     */
    boolean minSizeSet;

    /**
     * Maximum size
     *
     * @serial
     */
    Dimension maxSize;

    /**
     * Whether or not setMaximumSize has been invoked with a non-null value.
     */
    boolean maxSizeSet;

    /**
     * Ease-of-use constant for {@code getAlignmentY} and
     * {@code getAlignmentX}. Specifies an alignment to
     * the center of the component
     */
    public static final float CENTER_ALIGNMENT = 0.5f;

    /**
     * Ease-of-use constant for {@code getAlignmentY}.
     * Specifies an alignment to the bottom of the component.
     */
    public static final float BOTTOM_ALIGNMENT = 1.0f;

    /**
     * Ease-of-use constant for {@code getAlignmentX}.
     * Specifies an alignment to the left side of the component.
     */
    public static final float LEFT_ALIGNMENT = 0.0f;

    /**
     * Ease-of-use constant for {@code getAlignmentX}.
     * Specifies an alignment to the right side of the component.
     */
    public static final float RIGHT_ALIGNMENT = 1.0f;

    /**
     * If any {@code PropertyChangeListeners} have been registered,
     * the {@code changeSupport} field describes them.
     *
     * @serial
     * @see #addPropertyChangeListener
     * @see #removePropertyChangeListener
     * @since 1.2
     */
    private PropertyChangeSupport changeSupport;

    /**
     * Pseudoparameter for direct Geometry API (setLocation, setBounds setSize
     * to signal setBounds what's changing. Should be used under TreeLock.
     * This is only needed due to the inability to change the cross-calling
     * order of public and deprecated methods.
     */
    private int boundsOp = DEFAULT_OPERATION;

    public void addComponentListener(ComponentListener paramComponentListener) {
    }

    public static final int TOP = 1;
    public static final int LEFT = 2;
    public static final int BOTTOM = 3;
    public static final int RIGHT = 4;
    public static final int NEXT = 12;

    public Color getBackground() {
        return null;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public String getName() {
        return null;
    }

    public Container getParent() {
        return null;
    }

    public Dimension getPreferredSize() {
        return new Dimension(this.prefWidth, this.prefHeight);
    }

    public boolean isDisplayable() {
        return true;
    }

    public boolean isEnabled() {
        return false;
    }

    public boolean isPreferredSizeSet() {
        return this.prefSizeIsSet;
    }

    public boolean isVisible() {
        return true;
    }

    public void paint(Graphics paramGraphics) {
    }

    public void repaint() {
        update(null);
    }

    public void setBackground(int paramColor) {
    }

    public void setEnabled(boolean paramBoolean) {
    }

    void setBoundsOp(int paramInt) {
        assert (Thread.holdsLock(getTreeLock()));
        if (paramInt == 5) {
            this.boundsOp = 3;
        }
        else {
            if (this.boundsOp != 3)
                return;
            this.boundsOp = paramInt;
        }
    }

    @Deprecated
    public void move(int paramInt1, int paramInt2) {
        synchronized (getTreeLock()) {
            setBoundsOp(1);
            setBounds(paramInt1, paramInt2, this.width, this.height);
        }
    }

    public Dimension getSize() {
        return size();
    }

    public Dimension size() {
        return new Dimension(width, height);
    }

    public void setName(String paramString) {
    }


    public void setPreferredSize(Dimension paramDimension) {
        if (paramDimension == null) {
            this.prefWidth = 0;
            this.prefHeight = 0;
            this.prefSizeIsSet = false;
        }
        else {
            this.prefWidth = paramDimension.width;
            this.prefHeight = paramDimension.height;
            this.prefSizeIsSet = true;
        }
    }

    public void setSize(Dimension paramDimension) {
        if (paramDimension == null) {
            setSize(0, 0);
        }
        else {
            setSize(paramDimension.width, paramDimension.height);
        }
    }

    public void setSize(int paramInt1, int paramInt2) {
        this.width = paramInt1;
        this.height = paramInt2;
    }

    /**
     * Tests if this component is opaque. All "heavyweight" (natively-drawn)
     * components are opaque. A component is opaque if it draws all pixels in
     * the bounds; a lightweight component is partially transparent if it lets
     * pixels underneath show through. Subclasses that guarantee that all pixels
     * will be drawn should override this.
     *
     * @return true if this is opaque
     *
     * @see #isLightweight()
     * @since 1.2
     */
    public boolean isOpaque() {
        return !isLightweight();
    }

    /**
     * Return whether the component is lightweight. That means the component has
     * no native peer, but is displayable. This applies to subclasses of
     * Component not in this package, such as javax.swing.
     *
     * @return true if the component has a lightweight peer
     *
     * @see #isDisplayable()
     * @since 1.2
     */
    public boolean isLightweight() {
        return true;
    }

    public void setVisible(boolean paramBoolean) {
    }

    public void update(Graphics paramGraphics) {
        paint(paramGraphics);
    }

    public boolean isMinimumSizeSet() {
        return this.minSizeSet;
    }

    public Dimension getMinimumSize() {
        return minimumSize();
    }

    @Deprecated
    public Dimension minimumSize() {
        Dimension localDimension = this.minSize;
        if ((localDimension == null) || ((!(isMinimumSizeSet()))))
            synchronized (getTreeLock()) {
                localDimension = this.minSize;
            }
        return new Dimension(localDimension);
    }

    public Dimension getMaximumSize() {
        return new Dimension(maximumSizeImpl());
    }

    Dimension maximumSizeImpl() {
        Dimension size;
        if (maxSizeSet)
            size = maxSize;
        else
            size = DEFAULT_MAX_SIZE;
        return size;
    }

    public boolean isMaximumSizeSet() {
        return maxSizeSet;
    }

    public final Object getTreeLock() {
        return LOCK;
    }

    public void setBounds(int i, int j, int k, int l) {
    }

    public void addNotify() {
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        if (changeSupport == null)
            changeSupport = new PropertyChangeSupport(this);
        changeSupport.addPropertyChangeListener(listener);
    }

    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        if (changeSupport == null)
            changeSupport = new PropertyChangeSupport(this);
        changeSupport.addPropertyChangeListener(propertyName, listener);
    }

    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        if (changeSupport != null)
            changeSupport.removePropertyChangeListener(propertyName, listener);
    }
}
