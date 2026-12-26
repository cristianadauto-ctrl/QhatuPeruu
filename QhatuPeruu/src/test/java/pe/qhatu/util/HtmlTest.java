package pe.qhatu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HtmlTest {

    @Test
    void escapaLoQueElNavegadorInterpretaria() {
        assertEquals("&lt;img src=&quot;x&quot;&gt; &amp; &#39;y&#39;", Html.e("<img src=\"x\"> & 'y'"));
        assertEquals("Perú 25", Html.e("Perú 25"));
        assertEquals("", Html.e(null));
    }
}
