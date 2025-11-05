package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class TipoVehiculoEntity implements Serializable {
    private String idVehiculo;
    private String descripcion;
    private String idTipoTransporte;

}