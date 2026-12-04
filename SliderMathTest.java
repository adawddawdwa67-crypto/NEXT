package nextech.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SliderMathTest {

    @Test
    void mapsAndClamps() {
        assertEquals(0, SliderMath.percentFromMouse(50, 100, 200, 50));
        assertEquals(25, SliderMath.percentFromMouse(200, 100, 200, 50));
        assertEquals(50, SliderMath.percentFromMouse(900, 100, 200, 50));
        assertEquals(0, SliderMath.percentFromMouse(150, 100, 0, 50));
    }

    @Test
    void fillWidthMatches() {
        assertEquals(100, SliderMath.fillWidth(25, 200, 50));
        assertEquals(200, SliderMath.fillWidth(80, 200, 50));
    }
}
