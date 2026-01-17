package com.amber.gkamber.controllers;

import com.amber.gkamber.dto.EditUserRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.services.indirectServices.ProductService;
import com.amber.gkamber.services.indirectServices.ProductVendorMapService;
import com.amber.gkamber.services.indirectServices.UserService;
import com.amber.gkamber.utils.ImagePathUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rest/common")
@Tag(name = "Common services", description = "services common to all roles are to be found here")
public class CommonController extends AbstractController{

    private final ProductVendorMapService productVendorMapService;

    private final UserService userService;

    private final ImagePathUtil imagePathUtil;

    @GetMapping("/load/{productVendorMapId}/{imageName}")
    @Operation(
            summary = "loads the image ",
            description = "this API is to load the image",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> loadProductImage(@PathVariable Long productVendorMapId, @PathVariable String imageName) throws DataException {

        Resource resource = productVendorMapService.serveProductImage(productVendorMapId, imageName);
        String contentType = imagePathUtil.validateImageFileExtensionAndReturnContentType(imageName);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);

    }


    @PostMapping("/edit")
    @Operation(
            summary = "edit the user profile details ",
            description = "this API is to edit the user's profile",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> editUserInfo(@RequestBody EditUserRequest editUserRequest) throws DataException {
        return ResponseEntity.ok(userService.editUser(getLoggedInUser(), editUserRequest));
    }

}
