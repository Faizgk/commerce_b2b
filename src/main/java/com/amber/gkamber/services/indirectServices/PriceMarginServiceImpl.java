package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.models.PriceMarginModel;
import com.amber.gkamber.repository.PriceMarginRepository;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PriceMarginServiceImpl implements PriceMarginService{

    private final PriceMarginRepository priceMarginRepository;

    @Value("${default.admin.cut.percentage}")
    private Integer defaultAdminCutPercentage;

    @Value("${default.affiliate.cut.percentage}")
    private Integer defaultAffiliateCutPercentage;

    /**
     * Creates a new {@link PriceMarginModel} instance and populates it with default values.
     * <p>
     * This method is a convenient factory for initializing a {@code PriceMarginModel}
     * with predefined default percentages for the admin and affiliate cuts.
     *
     * @return A new, populated {@link PriceMarginModel} object with default values.
     */
    @Override
    public PriceMarginModel createProductMarginModel() {

        PriceMarginModel priceMarginModel = new PriceMarginModel();
        priceMarginModel.setAdminsCutPercentage(defaultAdminCutPercentage);
        priceMarginModel.setAffiliatesCutPercentage(defaultAffiliateCutPercentage);
        return priceMarginModel;
    }

    /**
     * Creates a new {@link PriceMarginModel} instance and populates it with the provided details.
     * <p>
     * This method ensures that the {@code adminCutPercentage} and {@code affiliateCutPercentage}
     * are valid. If either value is {@code null}, empty, or negative, it will be replaced
     * with the default cut percentage value.
     *
     * @param adminCutPercentage The percentage of the price for the admin. Negative values are replaced with a default.
     * @param affiliateCutPercentage The percentage of the price for the affiliate. Negative values are replaced with a default.
     * @return A new, populated {@link PriceMarginModel} object.
     */
    public PriceMarginModel createProductMarginModel(Integer adminCutPercentage, Integer affiliateCutPercentage) {

        PriceMarginModel priceMarginModel = new PriceMarginModel();
        priceMarginModel.setAdminsCutPercentage(
                NullEmptyUtils.isNullOrZeroOrNegative(adminCutPercentage)
                ? defaultAffiliateCutPercentage
                : adminCutPercentage);
        priceMarginModel.setAffiliatesCutPercentage(
                NullEmptyUtils.isNullOrZeroOrNegative(affiliateCutPercentage)
                ? defaultAffiliateCutPercentage
                : affiliateCutPercentage);
        return priceMarginModel;
    }

    @Override
    public PriceMarginModel save(PriceMarginModel priceMarginModel) {
        return priceMarginRepository.save(priceMarginModel);
    }
}
