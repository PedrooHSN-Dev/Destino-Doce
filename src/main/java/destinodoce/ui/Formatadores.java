package destinodoce.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

final class Formatadores {

    private static final NumberFormat FORMATO_MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private Formatadores() {
    }

    static String moeda(BigDecimal valor) {
        if (valor == null) {
            return FORMATO_MOEDA.format(BigDecimal.ZERO);
        }
        return FORMATO_MOEDA.format(valor).replace(' ', ' ');
    }
}
