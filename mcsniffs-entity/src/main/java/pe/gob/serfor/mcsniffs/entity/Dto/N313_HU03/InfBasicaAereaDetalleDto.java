package pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03;

import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.InformacionBasicaDetalleSubEntity;

@Data
public class InfBasicaAereaDetalleDto extends AuditoriaEntity implements Serializable {
    private Integer idInfBasica;
    private String codInfBasica;
    private String codNombreInfBasica;

    private String departamento;
    private String provincia;
    private String distrito;
    private String comunidad;
    private String cuenca;
    private Integer idPlanManejo;
    private Integer idInfBasicaDet;
    private String codInfBasicaDet;
    private String codSubInfBasicaDet;//TAB_1

    private String puntoVertice;

    private String nombre;
    private String acceso;
    private Integer numeroFamilia;
    private String actividad;
    private Boolean subsistencia;
    private Boolean perenne;
    private Boolean ganaderia;
    private Boolean caza;
    private Boolean pesca;
    private Boolean madera;
    private Boolean otroProducto;
    private Boolean ampliarAnexo;
    private String justificacion;
    private String especieExtraida;
    private Boolean marcar;

    private String referencia;
    private BigDecimal distanciaKm;
    private String tiempo;
    private String medioTransporte;
    private String epoca;
    private Integer idRios;
    private String descripcion;
    private BigDecimal areaHa;
    private BigDecimal areaHaPorcentaje;
    private String zonaVida;
    private Integer idFauna;
    private Integer idFlora;
    private String nombreRio;
    private String nombreLaguna;
    private String nombreQuebrada;

    private String  anexo;
    private Integer numeroPc;
    private BigDecimal areaTotal;
    private String nroHojaCatastral;
    private String nombreHojaCatastral;
    private Integer idTipoBosque;

    private String nombreComun;
    private String nombreCientifico;
    private String familia;

    private String observaciones;
    private String coordenadaUtm;

    private BigDecimal coordenadaEste;
    private BigDecimal coordenadaNorte;
     
    private BigDecimal coordenadaEsteFin;
    private BigDecimal coordenadaNorteFin;
    private String conflicto;
    private String solucion;

    private String subCuenca;
    private List<InformacionBasicaDetalleSubEntity> listInformacionBasicaDetSub;
    private String nroPc;
    private Boolean inicio; 
    private Integer idMedioTransporte;
    private String unidadFisiografica;

    private String geometria;
    private String nombreDepartamento;
    private String nombreProvincia;
    private String nombreDistrito;
    private String partidaRegistral;
    private String tituloPropiedad;
}
