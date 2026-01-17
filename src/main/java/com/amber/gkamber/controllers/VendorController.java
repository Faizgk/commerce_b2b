package com.amber.gkamber.controllers;

import com.amber.gkamber.dto.UploadProductRequest;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.services.directServices.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rest/vendor")
@Tag(name = "Vendor services", description = "upload products and other operations available to the vendors can be found here")
public class VendorController extends AbstractController{

    private final VendorService vendorService;

    @PostMapping(value = "/uploadProduct", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(
            summary = "Upload a product to the app ",
            description = "this API lets a vendor upload his product into the app along with images",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> uploadProduct( @ModelAttribute UploadProductRequest uploadProductRequest,
                                            @RequestPart("images")
                                                @ArraySchema(
                                                    schema = @Schema(type = "string", format = "binary"),
                                                    arraySchema = @Schema(description = "List of product images to upload"))
                                                List<MultipartFile> images
    ) throws DataException{
            return ResponseEntity.ok(vendorService.uploadProduct(uploadProductRequest, getLoggedInUser()));
    }

    @PostMapping(value = "/addStock")
    @Operation(
            summary = "add to the vendor stock count ",
            description = "this API lets vendor to add to his current stock count of a product",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> addStock(@RequestParam Long productVendorMapId, @RequestParam Long addCount ) throws DataException{
            return ResponseEntity.ok(vendorService.addVendorStock(productVendorMapId, getLoggedInUser(), addCount));
    }

    @PostMapping(value = "/subtractCount")
    @Operation(
            summary = "subtract the vendor stock count ",
            description = "this API lets vendor subtract a count from his current stock count of a product",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> subtractStock(@RequestParam Long productVendorMapId, @RequestParam Long subtractCount ) throws DataException{
        return ResponseEntity.ok(vendorService.subtractVendorStock(productVendorMapId, getLoggedInUser(), subtractCount));
    }

    @PostMapping(value = "/editProductDesc")
    @Operation(
            summary = "edit the vendor's product description",
            description = "this API lets vendor edit his product's description",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> editProductDesc(@RequestParam Long productVendorMapId, @RequestBody String description ) throws DataException{
        return ResponseEntity.ok(vendorService.editVendorSpecificProductDesc(productVendorMapId, description, getLoggedInUser()));
    }

    @PostMapping(value = "/deleteProduct")
    @Operation(
            summary = "delete the vendor's product",
            description = "this API lets vendor delete his product",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> deleteVendorProduct(@RequestParam Long productVendorMapId ) throws DataException{
        return ResponseEntity.ok(vendorService.deleteProductVendorMapping(productVendorMapId, getLoggedInUser()));
    }


    @PostMapping(value = "/category")
    @Operation(
            summary = "create the category",
            description = "this API lets vendor or admin create a new product category",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> createCategory( @RequestParam String category ) throws DataException{
            return ResponseEntity.ok(vendorService.createCategory(category, getLoggedInUser()));
    }

    @GetMapping(value = "/category")
    @Operation(
            summary = "fetch the categories",
            description = "this API lets vendor or admin fetch the product categories available",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> fetchProductCategories() throws DataException{
        return ResponseEntity.ok(vendorService.getCategories(getLoggedInUser()));
    }

    @GetMapping(value = "/fetchVendorProducts")
    @Operation(
            summary = "fetch the vendor's products",
            description = "this API lets vendor or admin fetch the info of his products",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> fetchVendorProducts(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException{
            return ResponseEntity.ok(vendorService.getVendorProducts(pageNumber, pageSize, getLoggedInUser()));
    }

    @GetMapping(value = "/fetchProductDetails")
    @Operation(
            summary = "fetch product details by id",
            description = "this API lets vendor or admin fetch the details of his product by id",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> fetchProductDetails(@RequestParam Long productVendorMapId) throws DataException{
            return ResponseEntity.ok(vendorService.getProductDetails(getLoggedInUser(), productVendorMapId));
    }

    @GetMapping(value = "/orders")
    @Operation(
            summary = "fetch orders received",
            description = "this API lets vendor or admin get the orders for them",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> fetchOrdersReceived(@RequestParam Integer pageNumber, @RequestParam Integer pageSize, @RequestParam(required = false)OrderEnum orderStatus) throws DataException{
        return ResponseEntity.ok(vendorService.getOrders(getLoggedInUser(), pageNumber, pageSize, orderStatus));
    }

    @PostMapping(value = "/orders/ship/{orderId}")
    @Operation(
            summary = "mark the product as shipped",
            description = "this API lets vendor mark his product as shipped to affiliate",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> markOrderAsShipped(@PathVariable Long orderId) throws DataException{
        return ResponseEntity.ok(vendorService.markOrderAsShipped(orderId, getLoggedInUser()));
    }

}
