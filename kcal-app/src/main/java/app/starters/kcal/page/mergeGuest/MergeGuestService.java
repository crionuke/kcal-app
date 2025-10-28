package app.starters.kcal.page.mergeGuest;

import app.starters.kcal.product.ProductService;
import app.starters.kcal.record.RecordService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class MergeGuestService {

    final RecordService recordService;
    final ProductService productService;

    public void mergeGuestData(final String guestUid, final String userId) {
        log.info("Merging guest data from {} to {}", guestUid, userId);
        recordService.transferOwnership(guestUid, userId);
        productService.transferOwnership(guestUid, userId);
    }
}
