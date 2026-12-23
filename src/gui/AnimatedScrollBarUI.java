package gui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Lightweight animated scrollbar UI (hover fade/expand effect).
 */
public class AnimatedScrollBarUI extends BasicScrollBarUI {
    private float alpha = 0.35f;
    private float targetAlpha = 0.35f;
    private int thumbInset = 4;
    private int targetInset = 4;
    private Timer animator;

    @Override
    protected void installListeners() {
        super.installListeners();
        scrollbar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                targetAlpha = 0.85f;
                targetInset = 2;
                startAnimator();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                targetAlpha = 0.35f;
                targetInset = 4;
                startAnimator();
            }
        });
    }

    private void startAnimator() {
        if (animator != null && animator.isRunning()) return;
        animator = new Timer(15, e -> {
            boolean done = true;
            float step = 0.08f;
            if (Math.abs(alpha - targetAlpha) > 0.01f) {
                alpha += (alpha < targetAlpha) ? Math.min(step, targetAlpha - alpha) : -Math.min(step, alpha - targetAlpha);
                done = false;
            }
            if (thumbInset != targetInset) {
                thumbInset += (thumbInset < targetInset) ? 1 : -1;
                done = false;
            }
            if (scrollbar != null) scrollbar.repaint();
            if (done) ((Timer) e.getSource()).stop();
        });
        animator.start();
    }

    @Override
    protected void configureScrollBarColors() {
        this.thumbColor = UITheme.PRIMARY;
        this.trackColor = new Color(0, 0, 0, 0);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Soft rounded track
        g2.setColor(new Color(220, 229, 226, 170));
        g2.fillRoundRect(trackBounds.x + 2, trackBounds.y + 2, trackBounds.width - 4, trackBounds.height - 4, 10, 10);
        g2.dispose();
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int a = Math.max(40, Math.min(230, (int) (alpha * 255)));
        int arc = 12;
        int x = thumbBounds.x + thumbInset;
        int y = thumbBounds.y + thumbInset;
        int w = Math.max(6, thumbBounds.width - thumbInset * 2);
        int h = Math.max(6, thumbBounds.height - thumbInset * 2);

        // Gradient thumb
        Color c1 = new Color(UITheme.PRIMARY.getRed(), UITheme.PRIMARY.getGreen(), UITheme.PRIMARY.getBlue(), a);
        Color c2 = new Color(120, 170, 155, Math.max(30, a - 25));
        GradientPaint gp = (scrollbar.getOrientation() == JScrollBar.VERTICAL)
                ? new GradientPaint(x, y, c1, x + w, y + h, c2)
                : new GradientPaint(x, y, c1, x + w, y, c2);
        g2.setPaint(gp);
        g2.fillRoundRect(x, y, w, h, arc, arc);

        // subtle highlight
        g2.setColor(new Color(255, 255, 255, Math.min(90, a / 2)));
        g2.drawRoundRect(x + 1, y + 1, Math.max(0, w - 2), Math.max(0, h - 2), arc - 2, arc - 2);
        g2.dispose();
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(8, 40);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            return new Dimension(12, super.getPreferredSize(c).height);
        }
        return new Dimension(super.getPreferredSize(c).width, 12);
    }
}
