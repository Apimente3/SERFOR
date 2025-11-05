package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;


@Getter
@Setter
public class DatosThEntity extends AuditoriaEntity implements Serializable {
    private Integer idDatosTh;
    private Integer idContratoDesktop;
    private Integer idUsuarioTitularth;
    private String nombreTitular;
    private String direccion;
    private String ubigeo;
    private Integer idPlanManejo;
    private String nroResolucion;
    private String parcela;
    private Date fechaIniPlan;
    private Date  fechaFinPlan;
    private String departamento;
    private String provincia;
    private String distrito;
    private String ruc;
    private String tipoplan;
    private String numeroRegistrolo;
    private String codigoRegentec;
    private String nombreRegente;
    private String asignado;
    private Integer idSincronizacion;
    private String tituloHabilitante;
}
