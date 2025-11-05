package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString(callSuper = true)
public class InventarioCensoForestalDTO {
    Integer idInventarioCensoForestal;
    Integer nuIdPlanManejo;

    List<InventarioCensoAprovechamientoDetalleDto> aprovechamientoDetalle;
}
