package com.amber.gkamber.controllers;


import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.services.directServices.AdminService;
import com.amber.gkamber.services.directServices.AffiliateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("rest/admin")
@Tag(name = "Admin services", description = "the services that are only available to the admin can be found here")
public class AdminController extends AbstractController{

    private final AdminService adminService;


    @GetMapping("/orders/margin")
    @Operation(
            summary = "Get list of orders cut details",
            description = "Returns list of orders cut details paginated",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getMarginDetails(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException {
        return ResponseEntity.ok(adminService.getOrdersWithMarginDetails(pageNumber, pageSize, getLoggedInUser()));
    }

    @GetMapping("/vendors")
    @Operation(
            summary = "Get list of vendors registered",
            description = "Returns list of vendors registered in the app",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getAllVendors(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException {
        return ResponseEntity.ok(adminService.getAllVendors(pageNumber, pageSize, getLoggedInUser()));
    }

    @GetMapping("/affiliates")
    @Operation(
            summary = "Get list of affiliates registered",
            description = "Returns list of affiliates registered in the app",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getAllAffiliates(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException {
        return ResponseEntity.ok(adminService.getAllAffiliates(pageNumber, pageSize, getLoggedInUser()));
    }

    @GetMapping(value = "/products")
    @Operation(
            summary = "get the products available ",
            description = "this API allows an affiliate to see the available products",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getProducts(@RequestParam Integer pageNumber, @RequestParam Integer pageSize) throws DataException{
        return ResponseEntity.ok(adminService.getProductsList(pageNumber, pageSize, getLoggedInUser()));

    }

    @GetMapping(value = "/vendors/{vendorId}/products")
    @Operation(
            summary = "get the products uploaded by a vendor ",
            description = "this API allows admin to see all the products of a vendor",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getProductsOfAVendor( @RequestParam Integer pageNumber, @RequestParam Integer pageSize, @PathVariable Long vendorId) throws DataException{
        return ResponseEntity.ok(adminService.getProductsListByVendor(pageNumber, pageSize, vendorId ,getLoggedInUser()));

    }

    @GetMapping("/analytics")
    @Operation(
            summary = "get analytics",
            description = "Returns analytics object with a lot of metrics for admin to see",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> getAnalytics(@RequestParam Long from, @RequestParam Long to) throws DataException {
        return ResponseEntity.ok(adminService.getAnalytics(from, to, getLoggedInUser()));
    }
}
