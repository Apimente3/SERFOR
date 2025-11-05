package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class InventarioForestalAnexo3DetalleDTO {
    private Integer idNombrecomun; //NU_ID_NOMBRE_COMUN
    private String nombreComun;// TX_NOMBRE_COMUN
    private Integer idBloque;// ID_BLOQUE
    private String bloque;// TX_BLOQUE
    private Integer idTipoBosque;// NU_ID_TIPO_BOSQUE

    private BigDecimal n10a20;// N20A30
    private BigDecimal n10a15;// N20A30
    private BigDecimal n15a20;// N20A30
    private BigDecimal n20a30;// N20A30
    private BigDecimal n30a40;// N30A40
    private BigDecimal n40a50;// N40A50
    private BigDecimal n50a60;// N50A60
    private BigDecimal n60a70;// N60A70
    private BigDecimal n70a80;// N60A70
    private BigDecimal n80a90;// N60A70
    private BigDecimal n70amas;// N70AMAS	AB20A30	AB30A40	AB40A50	AB50A60	AB60A70	AB70AMAS	V20A30	V30A40	V40A50	V50A60	V60A70	V70AMAS
    private BigDecimal n90amas;

    private BigDecimal ab10a20;
    private BigDecimal ab10a15;
    private BigDecimal ab15a20;
    private BigDecimal ab20a30;
    private BigDecimal ab30a40;
    private BigDecimal ab40a50;
    private BigDecimal ab50a60;
    private BigDecimal ab60a70;
    private BigDecimal ab70a80;
    private BigDecimal ab80a90;
    private BigDecimal ab70amas;
    private BigDecimal ab90amas;

    private BigDecimal v10a20;
    private BigDecimal v20a30;
    private BigDecimal v30a40;
    private BigDecimal v40a50;
    private BigDecimal v50a60;
    private BigDecimal v60a70;
    private BigDecimal v70a80;
    private BigDecimal v80a90;
    private BigDecimal v70amas;
    private BigDecimal v90amas;

    private BigDecimal totalN;
    private BigDecimal totalAb;
    private BigDecimal totalV;
    private BigDecimal totalNha;
    private BigDecimal totalAbha;
    private BigDecimal totalVha;
    List<InventarioEspecieDTO> inventarioEspecies;
}
