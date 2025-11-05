package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class EspecieForesltaPlanManejoDto {
    Integer idEspecie ;
    String nombreCientifico ;
    String nombreComun ;
   
}
