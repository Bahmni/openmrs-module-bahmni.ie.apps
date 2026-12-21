/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at https://www.bahmni.org/license/mplv2hd.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */

package org.bahmni.module.bahmni.ie.apps.controller;

import org.openmrs.api.context.Context;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.v1_0.controller.BaseRestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class DownloadPdf extends BaseRestController {
    private static final Path PDF_DIR = Paths.get("/home/bahmni/pdf/").toAbsolutePath().normalize();

    private final String baseUrl = "/rest/" + RestConstants.VERSION_1 + "/bahmniie/form";

    @Autowired
    ResourceLoader resourceLoader;

    @RequestMapping(value = baseUrl + "/download/{fileName:.+}", method = RequestMethod.GET)
    public @ResponseBody
    ResponseEntity<byte[]> download(@PathVariable("fileName") String fileName) throws IOException {
        if (!Context.isAuthenticated()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        Path resolved = resolveInside(PDF_DIR, fileName);
        if (resolved == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Resource pdfFile = resourceLoader.getResource(resolved.toUri().toString());
        InputStream in = pdfFile.getInputStream();
        byte[] contents = new byte[in.available()];
        in.read(contents);

        HttpHeaders headers = new HttpHeaders();
        String pdfFileName = "form.pdf";
        headers.setContentDispositionFormData(pdfFileName, pdfFileName);
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        ResponseEntity<byte[]> response = new ResponseEntity<>(contents, headers, HttpStatus.OK);

        return response;
    }

    /**
     * Resolves fileName against baseDir and returns the path only when it stays
     * inside baseDir, otherwise null.
     */
    static Path resolveInside(Path baseDir, String fileName) {
        try {
            Path resolved = baseDir.resolve(fileName).normalize();
            return resolved.startsWith(baseDir) && !resolved.equals(baseDir) ? resolved : null;
        } catch (InvalidPathException e) {
            return null;
        }
    }
}
