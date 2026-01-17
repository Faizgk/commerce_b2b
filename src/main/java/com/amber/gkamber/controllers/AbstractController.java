package com.amber.gkamber.controllers;

import com.amber.gkamber.models.UserModel;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AbstractController {

    protected UserModel getLoggedInUser(){

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return (UserModel) auth.getPrincipal();
    }
}
