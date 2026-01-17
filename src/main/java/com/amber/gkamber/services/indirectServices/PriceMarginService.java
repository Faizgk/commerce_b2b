package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.models.PriceMarginModel;
import org.springframework.stereotype.Service;

@Service
public interface PriceMarginService {

    PriceMarginModel createProductMarginModel();

    PriceMarginModel createProductMarginModel(Integer adminCutPercentage, Integer affiliateCutPercentage);

    PriceMarginModel save(PriceMarginModel priceMarginModel);
}
