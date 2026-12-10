package javax.swing;

import java.awt.Component;
import java.awt.Image;

public class JLabel extends JComponent implements SwingConstants {
    private int mnemonic;
    private int mnemonicIndex;
    private String text;
    private Icon defaultIcon;
    private Icon disabledIcon;
    private boolean disabledIconSet;
    private int verticalAlignment;
    private int horizontalAlignment;
    protected Component labelFor;

    public JLabel(String paramString, Icon paramIcon, int paramInt) {
        this.mnemonic = 0;
        this.mnemonicIndex = -1;
        this.text = "";
        this.defaultIcon = null;
        this.disabledIcon = null;
        this.disabledIconSet = false;
        this.verticalAlignment = 0;
        this.horizontalAlignment = 10;
        this.labelFor = null;
        setText(paramString);
        setIcon(paramIcon);
        setHorizontalAlignment(paramInt);
        updateUI();
    }

    public JLabel(String paramString) {
        this(paramString, null, 10);
    }

    public void setUI(LabelUI paramLabelUI) {
        // super.setUI(paramLabelUI);
        if ((this.disabledIconSet) || (this.disabledIcon == null))
            return;
        setDisabledIcon(null);
    }

    public void updateUI() {
        setUI(null);
    }

    public String getText() {
        return this.text;
    }

    public void setText(String paramString) {
        String str2 = this.text;
        this.text = paramString;
        firePropertyChange("text", str2, paramString);
        setDisplayedMnemonicIndex(0);
        if ((paramString != null) && (paramString.equals(str2)))
            return;
        revalidate();
    }

    public Icon getIcon() {
        return this.defaultIcon;
    }

    public void setIcon(Icon paramIcon) {
        Icon localIcon = this.defaultIcon;
        this.defaultIcon = paramIcon;
        if ((this.defaultIcon != localIcon) && (!(this.disabledIconSet)))
            this.disabledIcon = null;
        firePropertyChange("icon", localIcon, this.defaultIcon);
        if (this.defaultIcon == localIcon)
            return;
        if ((this.defaultIcon == null) || (localIcon == null) || (this.defaultIcon.getIconWidth() != localIcon.getIconWidth())
                || (this.defaultIcon.getIconHeight() != localIcon.getIconHeight()))
            revalidate();
    }

    private void firePropertyChange(String text2, Icon localIcon, Icon defaultIcon2) {
        // TODO Auto-generated method stub

    }

    public void setDisabledIcon(Icon paramIcon) {
        Icon localIcon = this.disabledIcon;
        this.disabledIcon = paramIcon;
        this.disabledIconSet = (paramIcon != null);
        firePropertyChange("disabledIcon", localIcon, paramIcon);
        if (paramIcon == localIcon)
            return;
        if ((paramIcon == null) || (localIcon == null) || (paramIcon.getIconWidth() != localIcon.getIconWidth())
                || (paramIcon.getIconHeight() != localIcon.getIconHeight()))
            revalidate();
        if (isEnabled())
            return;
    }

    private void firePropertyChange(String text2, int i, int mnemonic2) {
        // TODO Auto-generated method stub

    }

    public int getDisplayedMnemonic() {
        return this.mnemonic;
    }

    public void setDisplayedMnemonicIndex(int paramInt)
            throws IllegalArgumentException {
        int i = this.mnemonicIndex;
        if (paramInt == -1) {
            this.mnemonicIndex = -1;
        }
        else {
            String str = getText();
            int j = (str == null) ? 0 : str.length();
            if ((paramInt < -1) || (paramInt >= j))
                throw new IllegalArgumentException("index == " + paramInt);
        }
        this.mnemonicIndex = paramInt;
        firePropertyChange("displayedMnemonicIndex", i, paramInt);
        if (paramInt == i)
            return;
        revalidate();
    }

    protected int checkHorizontalKey(int paramInt, String paramString) {
        if ((paramInt == 2) || (paramInt == 0) || (paramInt == 4) || (paramInt == 10) || (paramInt == 11))
            return paramInt;
        throw new IllegalArgumentException(paramString);
    }

    protected int checkVerticalKey(int paramInt, String paramString) {
        if ((paramInt == 1) || (paramInt == 0) || (paramInt == 3))
            return paramInt;
        throw new IllegalArgumentException(paramString);
    }

    public void setVerticalAlignment(int paramInt) {
        if (paramInt == this.verticalAlignment)
            return;
        int i = this.verticalAlignment;
        this.verticalAlignment = checkVerticalKey(paramInt, "verticalAlignment");
        firePropertyChange("verticalAlignment", i, this.verticalAlignment);
    }

    public void setHorizontalAlignment(int paramInt) {
        if (paramInt == this.horizontalAlignment)
            return;
        int i = this.horizontalAlignment;
        this.horizontalAlignment = checkHorizontalKey(paramInt, "horizontalAlignment");
        firePropertyChange("horizontalAlignment", i, this.horizontalAlignment);
    }

    public boolean imageUpdate(Image paramImage, int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5) {
        if (!isShowing())
            return false;
        return super.imageUpdate(paramImage, paramInt1, paramInt2, paramInt3, paramInt4, paramInt5);
    }

    private boolean isShowing() {
        return false;
    }

    private void firePropertyChange(String text, String str2, String paramString) {
        // cmeng stub
    }
}