package pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio;

import lombok.Data;

@Data
public class VolumenComercialPromedioDetalleDto {
    String bloquequinquenal;
    Integer idTipoBosque;
    String tipoBosque;
    Double areaHa;
    String bloque;
    String periodoAprovechamiento;
    Integer idOrdenamientoProteccion;

    public void setIdTipoBosque(Integer idtipobosque) {
        idTipoBosque=idtipobosque;
    }
}
