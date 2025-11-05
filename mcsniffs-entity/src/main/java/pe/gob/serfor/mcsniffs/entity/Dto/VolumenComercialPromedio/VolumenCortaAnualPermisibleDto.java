package pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio;

import lombok.Data;
import java.math.BigDecimal;
@Data
public class VolumenCortaAnualPermisibleDto {
    Integer idTipoBosque;
    String bloque;
    String tipoBosque;
    BigDecimal areaHa;
    BigDecimal Porcentaje;
    BigDecimal volumenComercialPromedio;
    BigDecimal volumenComercialPromedioTotal;
    BigDecimal volumenComercialPromedioPonderado;
    BigDecimal volumenCortaAnualPermisible;
}
