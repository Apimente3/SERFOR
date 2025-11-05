package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ProteccionUmfEntity {

    private Integer idProteccionUmf;
    private Integer idPlanManejo;
    private Integer idActividad;
    private String actividad2;
    private String descripcion;
    private String estado;
    private Integer idUsuarioRegistro;
    private Integer idUsuarioModifica;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaRegistro;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaModifica;

    // Campos auxiliares para mostrar como String si es necesario
    private String fechaRegistroStr;
    private String fechaModificaStr;
}