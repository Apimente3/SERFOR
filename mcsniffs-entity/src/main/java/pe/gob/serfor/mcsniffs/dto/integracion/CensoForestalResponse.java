package pe.gob.serfor.mcsniffs.dto.integracion;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class CensoForestalResponse {

    private int idInventarioCensoForestalDet;
    private int idPlanManejo;
    private String numeroArbol;
    private String codigoArbol;
    private int idNombreCientifico;
    private String nombreCientifico;
    private int idNombreComun;
    private String nombreComun;
    private int idParcela;
    private String parcela;
    private String productoTipo;
    private BigDecimal dap;
    private BigDecimal alturaComercial;
    private BigDecimal volumen;
    private BigDecimal factorForma;
    private int idCondicionaArbol;
    private String CondicionaArbol;
    private BigDecimal coordenadaEste;
    private BigDecimal coordenadaNorte;
    private String estado;
    private String nota;
    private int idEmpresa;
    private int idUsuarioRegistro;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaRegistro;
    private int idUsuarioModificacion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificacion;

}
