package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.InformacionGeneralDetalle;
import pe.gob.serfor.mcsniffs.entity.PGMFArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoArchivo;

import javax.persistence.ParameterMode;

@Data
public class InformacionGeneralDto extends AuditoriaEntity implements Serializable {
	private String codigoTipo;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
	private Date fechaPresentacion;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
	private Date fechaInicio;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
	private Date fechaFin;
	private BigDecimal  volumenAnual;
	private BigDecimal  potencialMaderable;
	private String cuenca;
	private String subCuenca;
	private Integer nroAnexos ;
	private String nroResolucion;
	private String nroTituloPropiedad;
	private Integer nroTotalFamilias;
	private Integer nroPersonasInvolucradas;
	private Integer nroArbolesMaderables;
	private Integer nroArboleMaderSemilleros;
	private String superficieMaderable;
	private String volumenMaderables;
	private Integer nroArbolesNoMaderables;
	private Integer nroArboleNoMaderSemilleros;
	private String superficieNoMaderables;
	private String volumenNoMaderables;
	private BigDecimal totalIngresoEstimado;
	private BigDecimal totalCostoEstimado;
	private BigDecimal totalUtilidadesEstimado;
	private Integer idPlanManejo;
	private Integer aprovechamientoNoMaderable;
	private Integer idUsuarioRegistro;
	private Integer idInformacionGeneral;
	private String federacionComunidad;
	private Integer duracion;
	private String detalle;
	private String observacion;
	private String descripcion;
	private String codTipoActor;
	private String codTipoCncc;
	private String esReprLegal;
	private String correoEmpresa;
	private Integer duracionFinal;
	private String nombreEmpresaContTercero;
	private String domicilioEmpresaContTercero;
	private String nombreRepLegalEmpresaContTercero;
	private String domicilioRepLegalEmpresaContTercero;
	private String dniRepLegalEmpresaContTercero;
	private String rucEmpresaContTercero;
	private String descripcionPredio;
	private String zona;
	private String datum;
	private String horizontal;

	private BigDecimal  areaBosqueProduccion;
	private BigDecimal  areaProteccion;
	private String bloquesQuinquenales;
	private String contratoSuscritoTitularTituloHabilitante;
	private String numeroInscripcionRegistroRegente;
	private Integer idRegenteForestal;
	private String numeroDocumentoRegente;
	private String nombreRegenteForestal;
	private String certificadoHabilitacionRegente;
	private String domicilioLegalRegente;
	//
	private Integer numeroCorrelativo;
	private String numeroPc;
	private BigDecimal areaComunidadPredio;
	private String tipoAprovechamiento;
	private Integer idArchivoEmpresaConTercero;
	private Integer idPermisoForestal;
	//Listados
	private List<PGMFArchivoEntity> archivos;
	private List<PlanManejoArchivo> listaArchivos;
	private List<InformacionGeneralDetalle> lstUmf;

	//Datos para Listar (No Inser o Update)
	private String codigoTipoGeneral;
	private BigDecimal  areaTotal;
	private String domicilioLegal;
	private String domicilioLegalRepresentante;
	private String rucComunidad;
	private String nombreTitular;
	private String apellidoPaternoTitular;
	private String apellidoMaternoTitular;
	private String documentoTitular;
	private String representanteLegal;
	private String correoTitular;
	private String correoRepresentante;
	private String celularTitular;
	private String codigoTipoDocumentoTitular;
	private String descTipoDocumentoTitular;
	private String codigoTipoPersonaTitular;
	private String descTipoPersonaTitular;
	private String codigoTipoActor;
	private String codigoTipoCnCc;
	private String tipoDocTitular;
	private String tipoDocRepresentante;
	private String desctipoDocRepresentante;
	private String docRepresentante;
	private String nombreRepresentante;
	private String apellidoPaternoRepresentante;
	private String apellidoMaternoRepresentante;
	private String tituloHabilitante;
	//
	private String ubigeoTitular;
	private String departamentoTitular;
	private String provinciaTitular;
	private String distritoTitular;
	private String ubigeoRepresentante;
	private String departamentoRepresentante;
	private String provinciaRepresentante;
	private String distritoRepresentante;
	private String ubigeoTH;
	private String departamentoTH;
	private String provinciaTH;
	private String distritoTH;
	private String documentoElaborador;
	private String nombreElaborador;
	private String apellidoPaternoElaborador;
	private String apellidoMaternoElaborador;
}
