package pe.gob.serfor.mcsniffs.entity.Dto.Tala;

import java.io.Serializable;
import java.sql.Date;

import lombok.Data;

@Data
public class TalaRequestDto  implements Serializable{
    private Integer idPlanManejo;
    private String codigodArbol;
    private Integer pageNum;
    private Integer pageSize;
    private String codigoArbol;
    private String nombreCientifico;
    private String nombreComun;
    private Date fechaTalado;
    private Date fechaTrozado;
    private Integer trozado;
    private Integer idUsuarioRegistro;
    
    private Integer idCensoForestalDetalle; 
    private String codigoEstadoArbol;
    private String estadoArbol; 
    private Integer idSincronizacion;
}
