package pe.gob.serfor.mcsniffs.entity.Dto.Contrato;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;

@Getter
@Setter
public class ContratoGeometriaDto implements Serializable {
    private Integer idContratoArea;
    private Integer idContrato;
    private String nombreDepartamento;
    private Double areaHA;
    private Double areaAprobada;
    private String tipoOrigen;
    private Integer idOrigen;
    private Integer idUnidadAprovechamiento;
    private String estadoUA;
    private String ubigeo;
    private String geometry;
    private String tituloHabilitante;
    private String nombreCapa;
    private DepartamentoDto departamento;
    private ProvinciaDto provincia;
    private DistritoDto distrito;
}
