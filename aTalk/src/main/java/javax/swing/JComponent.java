package javax.swing;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Image;
import java.io.Serializable;

public abstract class JComponent extends Container implements Serializable {

    public void revalidate() {
    }

    public JComponent() {
    }

    public void updateUI() {
    }

    public void setPreferredSize(Dimension dimension) {
    }

    public void setOpaque(boolean b) {
    }

    public boolean isVisible() {
        return false;
    }

    public void setSelected(Object object) {
    }

    public Object getItem(int i) {
        return null;
    }

    public void repaint() {
    }

    public int getItemCount() {
        return 0;
    }

    public int getWidth() {
        return super.getWidth();
    }

    public int getHeight() {
        return super.getHeight();
    }

    public boolean imageUpdate(Image paramImage, int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5) {
        return false;
    }
}
