package model;

import java.awt.Color;

// ═══════════════════════════════════════════════════════════════════════════════
// RedCandy
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * A red-coloured candy.
 */
class RedCandy extends Candy {

    @Override
    public Color getColor() {
        return new Color(220, 50, 50);
    }

    @Override
    public String getType() {
        return "Red";
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// BlueCandy
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * A blue-coloured candy.
 */
class BlueCandy extends Candy {

    @Override
    public Color getColor() {
        return new Color(50, 120, 220);
    }

    @Override
    public String getType() {
        return "Blue";
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// GreenCandy
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * A green-coloured candy.
 */
class GreenCandy extends Candy {

    @Override
    public Color getColor() {
        return new Color(50, 200, 100);
    }

    @Override
    public String getType() {
        return "Green";
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// YellowCandy
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * A yellow-coloured candy.
 */
class YellowCandy extends Candy {

    @Override
    public Color getColor() {
        return new Color(240, 200, 30);
    }

    @Override
    public String getType() {
        return "Yellow";
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// PurpleCandy
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * A purple-coloured candy.
 */
class PurpleCandy extends Candy {

    @Override
    public Color getColor() {
        return new Color(160, 60, 220);
    }

    @Override
    public String getType() {
        return "Purple";
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// OrangeCandy
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * An orange-coloured candy.
 */
class OrangeCandy extends Candy {

    @Override
    public Color getColor() {
        return new Color(240, 130, 30);
    }

    @Override
    public String getType() {
        return "Orange";
    }
}