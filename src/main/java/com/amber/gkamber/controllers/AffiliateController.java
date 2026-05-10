package com.amber.gkamber.controllers;

import com.amber.gkamber.dto.OrderRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.services.directServices.AffiliateService;
import com.amber.gkamber.utils.ImagePathUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rest/affiliates")
@Tag(name = "Affiliate services", description = "get products and other operations available to the affiliates can be found here")
public class AffiliateController extends AbstractController{

    private final AffiliateService affiliateService;
    private final ImagePathUtil imagePathUtil;

    @GetMapping(value = "/product")
    @Operation(
            summary = "get the products available ",
            description = "this API allows an affiliate to see the available products",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getProducts(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException{
        return ResponseEntity.ok(affiliateService.getProductsList(pageNumber, pageSize, getLoggedInUser()));

    }

    @GetMapping(value = "/product/details/{productVendorMapId}")
    @Operation(
            summary = "get a product's details ",
            description = "this API allows an affiliate to get the info of a product",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getProductByProductVendorMapId(@PathVariable Long productVendorMapId) throws DataException{
        return ResponseEntity.ok(affiliateService.getProductDetailsById(productVendorMapId, getLoggedInUser()));

    }

    @GetMapping("product/{productVendorMapId}/image/{imageName}")
    @Operation(
            summary = "loads the image ",
            description = "this API is to load the image",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> loadProductImage(@PathVariable Long productVendorMapId, @PathVariable String imageName) throws DataException {

        Resource resource = affiliateService.serveProductImage(productVendorMapId, imageName);
        String contentType = imagePathUtil.validateImageFileExtensionAndReturnContentType(imageName);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);

    }

    @PostMapping(value = "product/{productVendorMapId}/order")
    @Operation(
            summary = "order a product ",
            description = "this API allows an affiliate to order a product",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> orderProduct(@PathVariable Long productVendorMapId, @RequestBody OrderRequest orderRequest) throws DataException{
        return ResponseEntity.ok(affiliateService.placeOrder(productVendorMapId, orderRequest, getLoggedInUser()));

    }

    @GetMapping(value = "/orders")
    @Operation(
            summary = "see your orders",
            description = "this API allows an affiliate to see their orders",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> seeOrders(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException{
        return ResponseEntity.ok(affiliateService.getOrders(pageNumber, pageSize, getLoggedInUser()));

    }

    @PostMapping(value = "/orders/{orderId}/complete")
    @Operation(
            summary = "mark the order as complete",
            description = "this API allows an affiliate to mark the order as complete",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> markOrderAsComplete(@PathVariable Long orderId) throws DataException{
        return ResponseEntity.ok(affiliateService.markOrderAsComplete(orderId, getLoggedInUser()));

    }


}
