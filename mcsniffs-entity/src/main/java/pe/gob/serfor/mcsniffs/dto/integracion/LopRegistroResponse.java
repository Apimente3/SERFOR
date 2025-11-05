package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;

@Getter
@Setter
public class LopRegistroResponse {

    private Integer registroId;
    private String numeroRegistro;
    private Integer establecimientoId;
    private String descripcion;
    private Integer estado;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaRegistro;
    private Integer createdBy;
    private Integer modifyBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
}
