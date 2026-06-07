package model;

class CandyFactory {

    /** Number of distinct candy types available. */
    static final int TYPE_COUNT = 6;

    /**
     * Creates a candy from an index.
     */
    static Candy create(int index) {
        return switch (index) {
            case 0 -> new RedCandy();
            case 1 -> new BlueCandy();
            case 2 -> new GreenCandy();
            case 3 -> new YellowCandy();
            case 4 -> new PurpleCandy();
            case 5 -> new OrangeCandy();
            default -> throw new IllegalArgumentException(
                    "Unknown candy index: " + index);
        };
    }
}
