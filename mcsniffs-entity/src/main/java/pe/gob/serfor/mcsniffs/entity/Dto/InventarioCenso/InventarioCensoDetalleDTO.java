package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString(callSuper = true)
public class InventarioCensoDetalleDTO {
    Integer idInventariocensoforestalDetalle;//INVD.NU_ID_INVENTARIOCENSOCENSOFORESTAL_DETALLE,
    Integer idNombreCientifico;//INVD.NU_ID_NOMBRE_CIENTIFICO,
    Integer idNombreComun; //INVD.NU_ID_NOMBRE_COMUN,
    String nombreComun; //INVD.TX_NOMBRE_COMUN,
    String nombreCientifico; //INVD.TX_NOMBRE_CIENTIFICO
    BigDecimal dmc;
    BigDecimal dmcPropuesto;
    BigDecimal categoriaDiametrica;
    String categoria;
    String familia;
}
