package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString(callSuper = true)
public class InventarioCensoAprovechamientoDetalleDto {
    Integer idInventariocensoAprovechamientolDetalle;//INVD.NU_ID_INVENTARIOCENSOCENSOFORESTAL_DETALLE,
    Integer idInventariocensoForestal;//INVD.NU_ID_INVENTARIOCENSO_FORESTAL,
    Integer idNombreCientifico;//INVD.NU_ID_NOMBRE_CIENTIFICO,
    Integer idNombreComun; //INVD.NU_ID_NOMBRE_COMUN,
    String nombreComun; //INVD.TX_NOMBRE_COMUN,
    String nombreCientifico; //INVD.TX_NOMBRE_CIENTIFICO

    BigDecimal numeroArbolPc2;
    BigDecimal numeroVolumenPc2;
    BigDecimal numeroRamas;
    BigDecimal numeroTocon;
    BigDecimal numeroCulata;
    BigDecimal numeroArbolTotal;
    BigDecimal numeroVolumenTotal;
    String estado;

    Integer idUsuario;
}
