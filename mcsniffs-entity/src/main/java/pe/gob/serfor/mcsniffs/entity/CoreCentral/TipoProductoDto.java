package pe.gob.serfor.mcsniffs.entity.CoreCentral;

import java.io.Serializable;

import lombok.Data;

@Data
public class TipoProductoDto implements Serializable{
    private short idProducto;
    private String tipoProducto;
    private int idUnidad;
    private int idRecurso;
    private String grupoRecurso;
    private String estado;
    private String codigo;
}
