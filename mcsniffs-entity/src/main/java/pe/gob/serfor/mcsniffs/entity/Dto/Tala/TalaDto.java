package pe.gob.serfor.mcsniffs.entity.Dto.Tala;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Data
public class TalaDto implements Serializable {
    private Integer idTala;
    private Integer idTalaDetalle; 
    private Integer idCensoForestalDetalle; 
    private Integer idCensoForestal; 
    private Integer idPlanManejo; 
    private String parcelaCorte;
    private String bloqueQuinquenal;
    private Integer faja;
    private Integer idCodigoEspecie;
    private String nombreComun;
    private String nombreCientifico;
    private Double dap;
    private Double alturaComercial;
    private Double alturaTotal;
    private Double volumen;
    private Double factorForma;
    private Double categoriaDiametrica;
    private String coorEste;
    private String coorNorte;
    private Double cantidad;
    private Double superficieComercial;
    private String condicionArbol;
    private String codigoTipoArbol;
    private String tipoArbol;
    private String codigoArbol;
    private String familia;
    private Date fechaTala;
    private Double volumenTala;
    private Date fechaTrozado;
    private Double volumenTrozado;
    private String codigoEstadoArbol;
    private String estadoArbol;
    private Integer idTalaDesktop;
    private Integer idUsuario; 
}
