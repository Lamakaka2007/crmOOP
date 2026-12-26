package az.avtoservis.service;

import az.avtoservis.model.Part;
import az.avtoservis.repository.PartRepository;
import az.avtoservis.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class StockService {
    private final PartRepository parts;
    private final WorkshopRepository workshops;

    public StockService(PartRepository parts, WorkshopRepository workshops) {
        this.parts = parts;
        this.workshops = workshops;
    }

    @Transactional(readOnly = true)
    public List<Part> list(CurrentUser user) {
        return parts.findByWorkshopIdOrderByName(user.workshopId());
    }

    public void create(CurrentUser user, String name, BigDecimal purchasePrice, BigDecimal salePrice,
                       int stock, int minStock) {
        parts.save(new Part(workshops.getReferenceById(user.workshopId()), name, purchasePrice, salePrice,
                stock, minStock));
    }

    public void receive(CurrentUser user, Long partId, int count) {
        parts.findByIdAndWorkshopId(partId, user.workshopId()).orElseThrow(NotFoundException::new).addStock(count);
    }
}
