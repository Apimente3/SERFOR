package pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Getter
@Setter
public class MesaPartesDto extends AuditoriaEntity implements Serializable {
    
    private Integer idMesaPartes;
    private Integer idPlanManejo;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaPresentacion;
    private String estadoPlanManejoMesaPartes;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaEstadoMesaPartes;
    private String maximoObs;
    private String notificacion;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaNotificacion;
    private String codigoTramite;
    private Boolean requisitoConforme;
    private String codigo;
    private String conforme;
    private String comentario;
    private String observacion;
    private String detalle;
    private String descripcion;
    private List<MesaPartesDetalleDto> listarMesaPartesDetalle;

    private String correo;

    private List<MesaPartesDetalleDto> listarMesaPartesRequisitosTUPA;
    private Timestamp fechaTramite;
    private String titular;
    private String tipoPlan;

}
