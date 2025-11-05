package pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class VolumenComercialPromedioEspecieDto {
    Integer idTipoBosque;
    String Bloque;
    String nombreComun;
    String nombreCientifico;
    Integer DMC;
    BigDecimal cantidadArb;
    BigDecimal totalArb;
    Double porcentajeArb;
    BigDecimal volumenComercialPromedio;
    BigDecimal volumenComercialPromedioTotal;
    BigDecimal volumenComercialPromedioPonderado;
    BigDecimal volumenCortaAnualPermisible;
}
