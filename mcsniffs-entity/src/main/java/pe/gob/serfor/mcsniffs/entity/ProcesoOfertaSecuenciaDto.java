package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProcesoOfertaSecuenciaDto extends AuditoriaEntity implements Serializable {
    private String autoridad;
    private String numeroProceso;
 
}
