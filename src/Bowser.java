import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Bowser {
    // 1. Encapsulation: Variables are private to protect data integrity.
    private double xpos;
    private double ypos;
    private double velX; // Replaced boolean directions with Vector Velocities
    private double velY;
    private int width;
    private int height;
    private Rectangle2D.Double hitbox; // Upgraded to Double precision for smooth collision

    private boolean isAlive = true;
    private int maxHealth;
    private int currentHealth;

    // 2. Visual Effects: Variables to control the breathing "Aura" animation
    private float auraPulse = 0f;
    private boolean pulseUp = true;

    // Constructor
    public Bowser(double xpos, double ypos, double velX, double velY, int width, int height, int maxHealth) {
        this.xpos = xpos;
        this.ypos = ypos;
        this.velX = velX;
        this.velY = velY;
        this.width = width;
        this.height = height;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.hitbox = new Rectangle2D.Double(xpos, ypos, width, height);
    }

    // 3. College Level Physics: Using delta-time (dt) ensures the game runs at the same
    // speed on a 60hz monitor as it does on a 144hz monitor.
    public void update(double dt) {
        if (!isAlive) return;

        // Apply velocity scaled by delta time
        this.xpos += this.velX * dt;
        this.ypos += this.velY * dt;

        // Screen collision logic with precise clamping to prevent getting "stuck" in walls
        if (this.xpos >= 1000 - this.width || this.xpos <= 0) {
            this.velX *= -1; // Bounce horizontal
            this.xpos = Math.max(0, Math.min(this.xpos, 1000 - this.width));
        }

        if (this.ypos >= 700 - this.height || this.ypos <= 0) {
            this.velY *= -1; // Bounce vertical
            this.ypos = Math.max(0, Math.min(this.ypos, 700 - this.height));
        }

        // Update precise hitbox
        this.hitbox.setRect(this.xpos, this.ypos, this.width, this.height);

        // Math for the pulsing aura effect
        updateAuraMath();
    }

    private void updateAuraMath() {
        // Sine-wave approximation logic for a breathing visual effect
        float pulseSpeed = 0.03f;
        if (pulseUp) {
            auraPulse += pulseSpeed;
            if (auraPulse >= 1.0f) pulseUp = false;
        } else {
            auraPulse -= pulseSpeed;
            if (auraPulse <= 0.0f) pulseUp = true;
        }
    }

    // 4. Insane Graphics: Overriding the render pipeline to use Graphics2D
    public void render(Graphics2D g2d) {
        if (!isAlive) return;

        // Enable Anti-Aliasing for smooth, modern graphics rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // --- DRAW THE AURA ---
        double centerX = xpos + (width / 2.0);
        double centerY = ypos + (height / 2.0);

        // The aura expands and contracts based on the auraPulse variable
        float radius = (float) (width * 1.5 + (auraPulse * 25));

        // Create a glowing gradient: Intense fire core fading into a transparent dark edge
        Point2D center = new Point2D.Double(centerX, centerY);
        float[] dist = {0.0f, 0.5f, 1.0f};
        Color[] colors = {
                new Color(255, 80, 0, 220),  // Searing orange core
                new Color(200, 0, 0, 120),   // Crimson mid-layer
                new Color(0, 0, 0, 0)        // Fades to nothing
        };

        RadialGradientPaint auraGradient = new RadialGradientPaint(center, radius, dist, colors);
        g2d.setPaint(auraGradient);

        // Draw the glowing aura behind the entity
        Ellipse2D.Double auraShape = new Ellipse2D.Double(centerX - radius, centerY - radius, radius * 2, radius * 2);
        g2d.fill(auraShape);

        // --- DRAW THE ENTITY ---
        // Draws a sleek, dark geometric body (since we aren't loading external Image files here)
        g2d.setColor(new Color(30, 30, 30));
        g2d.fillRoundRect((int)xpos, (int)ypos, width, height, 20, 20);

        // Draw a glowing "core" or "eyes"
        g2d.setColor(new Color(255, 50, 50));
        g2d.fillRect((int)xpos + width/4, (int)ypos + height/4, width/2, height/2);

        // (Optional Debugging: Draw the invisible Hitbox)
        // g2d.setColor(Color.GREEN);
        // g2d.draw(this.hitbox);
    }

    // Getters and Setters (College Level Best Practice)
    public Rectangle2D.Double getHitbox() { return hitbox; }
    public boolean isAlive() { return isAlive; }
    public void takeDamage(int damage) {
        this.currentHealth -= damage;
        if (this.currentHealth <= 0) this.isAlive = false;
    }
}