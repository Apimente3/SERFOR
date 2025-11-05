package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VolumenCortaDetalleDTO {
    private Integer arbolParcela1;
    private Integer arbolParcela2;
    private Integer arbolParcela3;
    private BigDecimal volumenParcela1;
    private BigDecimal volumenParcela2;
    private BigDecimal volumenParcela3;
    private Integer totalArboles;
    private BigDecimal totalVolumen;
    private Integer arbolPC1FC1;
    private Integer arbolPC1FC2;
    private Integer arbolPC1FC3;
    private Integer arbolPC2FC1;
    private Integer arbolPC2FC2;
    private Integer arbolPC2FC3;
    private Integer arbolPC3FC1;
    private Integer arbolPC3FC2;
    private Integer arbolPC3FC3;
    private BigDecimal volumenPC1FC1;
    private BigDecimal volumenPC1FC2;
    private BigDecimal volumenPC1FC3;
    private BigDecimal volumenPC2FC1;
    private BigDecimal volumenPC2FC2;
    private BigDecimal volumenPC2FC3;
    private BigDecimal volumenPC3FC1;
    private BigDecimal volumenPC3FC2;
    private BigDecimal volumenPC3FC3;
    private Integer idNombreCientifico; //NU_ID_NOMBRE_CIENTIFICO;
    private Integer idNombrecomun; //NU_ID_NOMBRE_COMUN;
    private String nombreCientifico; //TX_NOMBRE_CIENTIFICO;
    private String nombreComun; //TX_NOMBRE_COMUN;

}
