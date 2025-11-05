package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;

@Getter
@Setter
public class LopProveedorResponse {

    private Integer proveedorId;
    private Integer establecimientoId;
    private String ruc;
    private String contratoNo;
    private Integer planId;
    private String sunatRucEstado;
    private String sunatRucCondicion;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date sunatStatusFecha;
    private String estado;
    private Integer createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    private Integer modifyBy;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    private Integer numProveedor;
    private String origenRecursoId;
    private String resolucion;
    private Integer establecimientoOrigenId;
    private Integer parentId;

    private Integer planIdOrigen;
}
