package java.awt;

import java.awt.event.ContainerListener;

import org.atalk.impl.neomedia.jmfext.media.renderer.video.JAWTRendererVideoComponent;

public class Container extends Component {
    LayoutManager layoutMgr;

    public LayoutManager getLayout() {
        return null;
    }

    public void removeAll() {
    }

    public void remove(Component comp) {
    }

    public synchronized void addContainerListener(ContainerListener l) {
    }

    public boolean isValid() {
        return true;
    }

    final void invalidateIfValid() {
        if (!(isValid()))
            return;
        invalidate();
    }

    private void invalidate() {
        // TODO Auto-generated method stub

    }

    public Object getComponent() {
        // TODO Auto-generated method stub
        return null;
    }

    public Component add(Component comp, int index) {
        addImpl(comp, null, index);
        return comp;
    }

    public void add(Component comp, Object constraints) {
    }

    public Component add(Component paramComponent) {
        addImpl(paramComponent, null, -1);
        return paramComponent;
    }


    public Component add(String paramString, Component paramComponent) {
        addImpl(paramComponent, paramString, -1);
        return paramComponent;
    }

    private void addImpl(
            Component paramComponent,
            Object object, int i) {
        // TODO Auto-generated method stub

    }

    public void add(Component comp, Object constraints, int index) {
    }

    public void validate() {
    }

    public void doLayout() {
    }

    public void setLayout(LayoutManager paramLayoutManager) {
        layoutMgr = paramLayoutManager;
        invalidateIfValid();
    }

    public int getComponentCount() {
        return 0;
    }

    public Component getComponent(int n) {
        return null;
    }

    public Component[] getComponents() {
        return new Component[0];
    }

    public int getComponentZOrder(JAWTRendererVideoComponent vComponent) {
        return 0;
    }
}
