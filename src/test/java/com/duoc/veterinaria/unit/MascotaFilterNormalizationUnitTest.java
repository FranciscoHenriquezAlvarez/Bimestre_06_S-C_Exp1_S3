package com.duoc.veterinaria.unit;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.duoc.veterinaria.controller.MascotaController;
import com.duoc.veterinaria.controller.MascotaRestController;

import static org.assertj.core.api.Assertions.assertThat;

class MascotaFilterNormalizationUnitTest {

    private final MascotaController mascotaController = new MascotaController(null);
    private final MascotaRestController mascotaRestController = new MascotaRestController(null);

    @Test
    void normalizeTextFilterConvierteVaciosYEspaciosANull() {
        assertThat(invokeNormalizeText(mascotaController, "")).isNull();
        assertThat(invokeNormalizeText(mascotaController, "   ")).isNull();
        assertThat(invokeNormalizeText(mascotaRestController, "")).isNull();
        assertThat(invokeNormalizeText(mascotaRestController, " Providencia ")).isEqualTo("Providencia");
    }

    @Test
    void normalizeGeneroFilterIgnoraVacioYTodosPeroConservaGeneroReal() {
        assertThat(invokeNormalizeGenero(mascotaController, "")).isNull();
        assertThat(invokeNormalizeGenero(mascotaController, "Todos")).isNull();
        assertThat(invokeNormalizeGenero(mascotaRestController, "   ")).isNull();
        assertThat(invokeNormalizeGenero(mascotaRestController, "Macho")).isEqualTo("Macho");
    }

    private String invokeNormalizeText(Object target, String value) {
        return (String) ReflectionTestUtils.invokeMethod(target, "normalizeTextFilter", value);
    }

    private String invokeNormalizeGenero(Object target, String value) {
        return (String) ReflectionTestUtils.invokeMethod(target, "normalizeGeneroFilter", value);
    }
}
