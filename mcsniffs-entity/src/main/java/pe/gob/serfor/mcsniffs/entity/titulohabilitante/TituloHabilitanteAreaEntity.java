package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;

@Data
@EqualsAndHashCode(callSuper = false)
public class TituloHabilitanteAreaEntity extends BaseEntity {
	Integer idPlanManejo;
	private Integer idTitulohabilitanteArea;
	private Integer idTitulohabilitante; // NU_ID_TITULOHABILITANTE int Unchecked
	private String 	titulohabilitante; // NU_ID_TITULOHABILITANTE int Unchecked
	private String nombreDepartamento; // TX_NOMBRE_DEPARTAMENTO varchar(100) Checked
	private Double superficie; 
	private Double superficieAprobada; // NU_SUPERFICIE_APROBADA numeric(18, 4) Checked
	private Integer idArchivo; // NU_SHAPEFILE_ASOCIADO int Checked
	private String tipoOrigen; // TX_TIPO_ORIGEN varchar(20) Checked
	private String tipoCapa;
	private Integer idOrigen; // NU_ID_ORIGEN int Checked
	private Integer idUnidadAprovechamiento; // NU_ID_UNIDAD_APROVECHAMIENTO int Checked
	private String ubigeo; // TX_UBIGEO varchar(20) Checked
	private String estadoUa; // TX_ESTADO_UA varchar(100) Checked
	private String estado; // TX_ESTADO char(5) Checked
	
	private String observaciones; // TX_OBSERVACIONES varchar(500) Checked
	
	private GeometriaEntity geometria;
	private List<GeometriaEntity> geometrias;

	private DepartamentoDto departamento;
    private ProvinciaDto provincia;
    private DistritoDto distrito;
	public TituloHabilitanteAreaEntity() {
		this.geometria = new GeometriaEntity();
		this.geometrias = new ArrayList<>();
	}
}
