package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanManejoDivAdminDto extends BaseEntity{
    
    
    private String tipo;
    private BigDecimal area;
 
}
